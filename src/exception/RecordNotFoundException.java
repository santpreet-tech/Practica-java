package exception;

/**
 * Thrown when a requested poster, evaluator, criterion, or assignment does not exist.
 */
public class RecordNotFoundException extends Exception {
    public RecordNotFoundException(String message) {
        super(message);
    }
}
