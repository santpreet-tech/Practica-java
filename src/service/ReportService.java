package service;

import dao.AssignmentDAO;
import dao.CriterionDAO;
import dao.EvaluatorDAO;
import dao.PosterDAO;
import dao.ScoreDAO;
import model.Assignment;
import model.Criterion;
import model.Evaluator;
import model.EvaluatorSummaryRow;
import model.PendingReviewRow;
import model.Poster;
import model.RankedPosterRow;
import model.Score;
import model.Status;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Aggregates evaluation data into ranked poster results, evaluator summaries, and pending reports.
 */
public class ReportService {
    private final PosterDAO posterDAO;
    private final EvaluatorDAO evaluatorDAO;
    private final CriterionDAO criterionDAO;
    private final AssignmentDAO assignmentDAO;
    private final ScoreDAO scoreDAO;

    public ReportService() {
        this(new PosterDAO(), new EvaluatorDAO(), new CriterionDAO(), new AssignmentDAO(), new ScoreDAO());
    }

    public ReportService(
            PosterDAO posterDAO,
            EvaluatorDAO evaluatorDAO,
            CriterionDAO criterionDAO,
            AssignmentDAO assignmentDAO,
            ScoreDAO scoreDAO) {
        this.posterDAO = posterDAO;
        this.evaluatorDAO = evaluatorDAO;
        this.criterionDAO = criterionDAO;
        this.assignmentDAO = assignmentDAO;
        this.scoreDAO = scoreDAO;
    }

    /**
     * Generates ranked poster results for posters with at least one DONE assignment.
     */
    public List<RankedPosterRow> getRankedPosters() {
        Map<String, Poster> posterMap = posterDAO.findAll().stream()
                .collect(Collectors.toMap(Poster::getSubmissionId, p -> p));
        Map<Integer, Double> assignmentScores = computeDoneAssignmentScores();
        List<Assignment> doneAssignments = assignmentDAO.findAll().stream()
                .filter(a -> a.getStatus() == Status.DONE)
                .toList();

        Map<String, Double> avgByPoster = doneAssignments.stream()
                .collect(Collectors.groupingBy(
                        Assignment::getSubmissionId,
                        Collectors.averagingDouble(a -> assignmentScores.getOrDefault(a.getAssignmentId(), 0.0))));

        Map<String, Long> countByPoster = doneAssignments.stream()
                .collect(Collectors.groupingBy(Assignment::getSubmissionId, Collectors.counting()));

        List<RankedPosterRow> sortedRows = avgByPoster.entrySet().stream()
                .map(entry -> {
                    Poster poster = posterMap.get(entry.getKey());
                    String title = poster != null ? poster.getTitle() : entry.getKey();
                    String category = poster != null ? poster.getCategory() : "";
                    int reviews = countByPoster.getOrDefault(entry.getKey(), 0L).intValue();
                    return new RankedPosterRow(0, entry.getKey(), title, category, entry.getValue(), reviews);
                })
                .sorted(Comparator.comparingDouble(RankedPosterRow::finalScore).reversed()
                        .thenComparing(RankedPosterRow::title))
                .toList();

        // Assign competition-style ranks (ties share the same rank).
        List<RankedPosterRow> ranked = new ArrayList<>(sortedRows.size());
        int currentRank = 0;
        double previousScore = Double.NaN;
        for (int i = 0; i < sortedRows.size(); i++) {
            RankedPosterRow row = sortedRows.get(i);
            if (i == 0 || Math.abs(row.finalScore() - previousScore) > 1e-9) {
                currentRank = i + 1;
                previousScore = row.finalScore();
            }
            ranked.add(new RankedPosterRow(
                    currentRank,
                    row.submissionId(),
                    row.title(),
                    row.category(),
                    row.finalScore(),
                    row.reviewCount()));
        }
        return ranked;
    }

    /**
     * Summarizes assigned, completed, pending counts and average score per evaluator.
     */
    public List<EvaluatorSummaryRow> getEvaluatorSummary() {
        List<Evaluator> evaluators = evaluatorDAO.findAll();
        List<Assignment> assignments = assignmentDAO.findAll();
        Map<Integer, Double> assignmentScores = computeDoneAssignmentScores();

        Map<String, List<Assignment>> byEvaluator = assignments.stream()
                .collect(Collectors.groupingBy(Assignment::getEvaluatorId));

        return evaluators.stream()
                .sorted(Comparator.comparing(Evaluator::getName))
                .map(evaluator -> {
                    List<Assignment> assigned = byEvaluator.getOrDefault(evaluator.getEvaluatorId(), List.of());
                    int assignedCount = assigned.size();
                    int completedCount = (int) assigned.stream()
                            .filter(a -> a.getStatus() == Status.DONE)
                            .count();
                    int pendingCount = assignedCount - completedCount;
                    double avgScore = assigned.stream()
                            .filter(a -> a.getStatus() == Status.DONE)
                            .mapToDouble(a -> assignmentScores.getOrDefault(a.getAssignmentId(), 0.0))
                            .average()
                            .orElse(0.0);
                    return new EvaluatorSummaryRow(
                            evaluator.getEvaluatorId(),
                            evaluator.getName(),
                            evaluator.getDepartment(),
                            assignedCount,
                            completedCount,
                            pendingCount,
                            avgScore);
                })
                .toList();
    }

    /**
     * Lists every PENDING assignment with poster title and evaluator name.
     */
    public List<PendingReviewRow> getPendingReviews() {
        Map<String, Poster> posterMap = posterDAO.findAll().stream()
                .collect(Collectors.toMap(Poster::getSubmissionId, p -> p));
        Map<String, Evaluator> evaluatorMap = evaluatorDAO.findAll().stream()
                .collect(Collectors.toMap(Evaluator::getEvaluatorId, e -> e));

        return assignmentDAO.findAll().stream()
                .filter(a -> a.getStatus() == Status.PENDING)
                .sorted(Comparator.comparingInt(Assignment::getAssignmentId))
                .map(a -> {
                    Poster poster = posterMap.get(a.getSubmissionId());
                    Evaluator evaluator = evaluatorMap.get(a.getEvaluatorId());
                    return new PendingReviewRow(
                            a.getAssignmentId(),
                            a.getSubmissionId(),
                            poster != null ? poster.getTitle() : a.getSubmissionId(),
                            a.getEvaluatorId(),
                            evaluator != null ? evaluator.getName() : a.getEvaluatorId());
                })
                .toList();
    }

    /**
     * Computes weighted score out of 100 for each DONE assignment using HashMap and Streams.
     */
    private Map<Integer, Double> computeDoneAssignmentScores() {
        Map<Integer, Criterion> criterionMap = criterionDAO.findAll().stream()
                .collect(Collectors.toMap(Criterion::getCriterionId, c -> c));

        Map<Integer, List<Score>> scoresByAssignment = scoreDAO.findAll().stream()
                .collect(Collectors.groupingBy(Score::getAssignmentId));

        Map<Integer, Double> result = new HashMap<>();
        for (Map.Entry<Integer, List<Score>> entry : scoresByAssignment.entrySet()) {
            double weighted = entry.getValue().stream()
                    .mapToDouble(s -> {
                        Criterion c = criterionMap.get(s.getCriterionId());
                        if (c == null || c.getMaxMarks() <= 0) {
                            return 0.0;
                        }
                        return (s.getMarks() / c.getMaxMarks()) * c.getWeight();
                    })
                    .sum();
            result.put(entry.getKey(), weighted);
        }
        return result;
    }
}
