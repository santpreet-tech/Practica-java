package model;

/**
 * Immutable report row describing an uncompleted evaluation assignment.
 */
public record PendingReview(
        int assignmentId,
        String submissionId,
        String posterTitle,
        String evaluatorId,
        String evaluatorName) {
}
