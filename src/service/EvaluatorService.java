package service;

import dao.CriterionDAO;
import dao.EvaluatorDAO;
import exception.DuplicateRecordException;
import model.Criterion;
import model.Evaluator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.stream.Collectors;

/**
 * Manages evaluator registration and read-only rubric criteria access.
 */
public class EvaluatorService {
    private final EvaluatorDAO evaluatorDAO;
    private final CriterionDAO criterionDAO;

    public EvaluatorService() {
        this(new EvaluatorDAO(), new CriterionDAO());
    }

    public EvaluatorService(EvaluatorDAO evaluatorDAO, CriterionDAO criterionDAO) {
        this.evaluatorDAO = evaluatorDAO;
        this.criterionDAO = criterionDAO;
    }

    /**
     * Validates evaluator fields, rejects duplicate IDs, and persists the evaluator.
     */
    public void registerEvaluator(Evaluator evaluator) throws DuplicateRecordException {
        if (evaluator == null) {
            throw new IllegalArgumentException("Evaluator details are required.");
        }
        String id = trimToEmpty(evaluator.getEvaluatorId());
        String name = trimToEmpty(evaluator.getName());
        String department = trimToEmpty(evaluator.getDepartment());

        if (id.isEmpty() || name.isEmpty()) {
            throw new IllegalArgumentException("Evaluator ID and name are required.");
        }
        if (department.isEmpty()) {
            throw new IllegalArgumentException("Department is required.");
        }
        if (evaluatorDAO.existsById(id)) {
            throw new DuplicateRecordException("Evaluator ID already exists: " + id);
        }
        evaluatorDAO.insert(new Evaluator(id, name, department));
    }

    /**
     * Returns all evaluators.
     */
    public ArrayList<Evaluator> getAllEvaluators() {
        return evaluatorDAO.findAll();
    }

    /**
     * Builds a HashMap of evaluators indexed by evaluator ID.
     */
    public HashMap<String, Evaluator> getEvaluatorMap() {
        return evaluatorDAO.findAll().stream()
                .collect(Collectors.toMap(
                        Evaluator::getEvaluatorId,
                        e -> e,
                        (first, second) -> first,
                        HashMap::new));
    }

    /**
     * Returns all predefined evaluation criteria.
     */
    public ArrayList<Criterion> getAllCriteria() {
        return criterionDAO.findAll();
    }

    private String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
