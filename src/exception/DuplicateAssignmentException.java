package exception;

/**
 * Thrown when assigning a poster to an evaluator who is already assigned to it.
 */
public class DuplicateAssignmentException extends DuplicateRecordException {
    public DuplicateAssignmentException(String submissionId, String evaluatorId) {
        super("Duplicate assignment: poster " + submissionId + " is already assigned to evaluator " + evaluatorId);
    }
}
