package exception;

/**
 * Thrown when registering a poster with a submission ID that already exists.
 */
public class DuplicateSubmissionException extends DuplicateRecordException {
    public DuplicateSubmissionException(String submissionId) {
        super("Poster submission ID already exists: " + submissionId);
    }
}
