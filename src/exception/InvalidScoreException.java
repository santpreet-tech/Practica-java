package exception;

/**
 * Thrown when submitted criterion marks are missing, negative, or exceed the maximum marks.
 */
public class InvalidScoreException extends Exception {
    public InvalidScoreException(String message) {
        super(message);
    }
}
