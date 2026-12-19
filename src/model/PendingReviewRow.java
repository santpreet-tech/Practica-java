package model;

/**
 * Immutable report row describing an evaluation assignment still awaiting scores.
 */
public record PendingReviewRow(
        int assignmentId,
        String submissionId,
        String posterTitle,
        String evaluatorId,
        String evaluatorName) {
}
