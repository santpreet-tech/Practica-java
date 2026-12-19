package service;

import dao.AssignmentDAO;
import dao.CriterionDAO;
import dao.EvaluatorDAO;
import dao.PosterDAO;
import dao.ScoreDAO;
import exception.DuplicateAssignmentException;
import exception.InvalidScoreException;
import exception.RecordNotFoundException;
import model.Assignment;
import model.Criterion;
import model.Evaluator;
import model.Poster;
import model.Score;
import model.Status;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Handles assignment creation, duplicate prevention, mark validation, and score submission.
 */
public class EvaluationService {
    private final PosterDAO posterDAO;
    private final EvaluatorDAO evaluatorDAO;
    private final CriterionDAO criterionDAO;
    private final AssignmentDAO assignmentDAO;
    private final ScoreDAO scoreDAO;

    public EvaluationService() {
        this(new PosterDAO(), new EvaluatorDAO(), new CriterionDAO(), new AssignmentDAO(), new ScoreDAO());
    }

    public EvaluationService(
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
     * Assigns a poster to an evaluator after verifying existence and checking duplicate pairs.
     */
    public int assign(String submissionId, String evaluatorId)
            throws RecordNotFoundException, DuplicateAssignmentException {
        if (submissionId == null || submissionId.isBlank()
                || evaluatorId == null || evaluatorId.isBlank()) {
            throw new IllegalArgumentException("Both poster and evaluator must be selected.");
        }

        HashMap<String, Poster> posterMap = posterDAO.findAll().stream()
                .collect(Collectors.toMap(Poster::getSubmissionId, p -> p, (a, b) -> a, HashMap::new));
        HashMap<String, Evaluator> evaluatorMap = evaluatorDAO.findAll().stream()
                .collect(Collectors.toMap(Evaluator::getEvaluatorId, e -> e, (a, b) -> a, HashMap::new));

        if (!posterMap.containsKey(submissionId)) {
            throw new RecordNotFoundException("Poster not found: " + submissionId);
        }
        if (!evaluatorMap.containsKey(evaluatorId)) {
            throw new RecordNotFoundException("Evaluator not found: " + evaluatorId);
        }

        HashSet<String> existingKeys = assignmentDAO.findAll().stream()
                .map(Assignment::getCompositeKey)
                .collect(Collectors.toCollection(HashSet::new));

        String key = submissionId + "-" + evaluatorId;
        if (existingKeys.contains(key)) {
            throw new DuplicateAssignmentException(submissionId, evaluatorId);
        }

        Assignment assignment = new Assignment(0, submissionId, evaluatorId, Status.PENDING);
        return assignmentDAO.insert(assignment);
    }

    /**
     * Validates marks against every criterion limit, saves scores in batch, and marks DONE.
     */
    public void recordScores(int assignmentId, Map<Integer, Double> marksByCriterionId)
            throws RecordNotFoundException, InvalidScoreException {
        Assignment assignment = assignmentDAO.findById(assignmentId)
                .orElseThrow(() -> new RecordNotFoundException("Assignment not found: #" + assignmentId));

        if (assignment.getStatus() == Status.DONE) {
            throw new InvalidScoreException(
                    "Assignment #" + assignmentId + " is already DONE and cannot be scored again.");
        }

        ArrayList<Criterion> criteria = criterionDAO.findAll();
        if (criteria.isEmpty()) {
            throw new RecordNotFoundException("No evaluation criteria are configured in the database.");
        }
        if (marksByCriterionId == null) {
            throw new InvalidScoreException("Scores are required for every evaluation criterion.");
        }

        List<Score> validatedScores = new ArrayList<>();
        for (Criterion criterion : criteria) {
            Double marks = marksByCriterionId.get(criterion.getCriterionId());
            if (marks == null || Double.isNaN(marks) || Double.isInfinite(marks)) {
                throw new InvalidScoreException(
                        "Missing marks for criterion '" + criterion.getName() + "'.");
            }
            if (marks < 0 || marks > criterion.getMaxMarks()) {
                throw new InvalidScoreException(
                        "Invalid marks for '" + criterion.getName() + "': " + marks
                        + " must be between 0 and " + criterion.getMaxMarks() + ".");
            }
            validatedScores.add(new Score(assignmentId, criterion.getCriterionId(), marks));
        }

        scoreDAO.saveScoresAndMarkDone(assignmentId, validatedScores);
    }

    /**
     * Computes the weighted score out of 100 for a single assignment's criterion marks.
     */
    public double calculateWeightedScore(List<Score> scores, Map<Integer, Criterion> criterionMap) {
        double total = 0.0;
        for (Score score : scores) {
            Criterion criterion = criterionMap.get(score.getCriterionId());
            if (criterion != null && criterion.getMaxMarks() > 0) {
                total += (score.getMarks() / criterion.getMaxMarks()) * criterion.getWeight();
            }
        }
        return total;
    }

    public ArrayList<Assignment> getAllAssignments() {
        return assignmentDAO.findAll();
    }

    /**
     * Returns only PENDING assignments using the Stream API.
     */
    public ArrayList<Assignment> getPendingAssignments() {
        return assignmentDAO.findAll().stream()
                .filter(a -> a.getStatus() == Status.PENDING)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Criterion> getAllCriteria() {
        return criterionDAO.findAll();
    }
}
