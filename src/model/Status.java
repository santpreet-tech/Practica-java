package model;

/**
 * Tracks whether an evaluation assignment is waiting for marks or completed.
 */
public enum Status {
    PENDING,
    DONE;

    /**
     * Converts a database status string into the matching enum value.
     */
    public static Status fromString(String value) {
        if (value == null) {
            return PENDING;
        }
        return Status.valueOf(value.trim().toUpperCase());
    }
}
