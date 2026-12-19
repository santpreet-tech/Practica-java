package model;

/**
 * Immutable report row summarizing an evaluator's workload and average score given.
 */
public record EvaluatorSummaryRow(
        String evaluatorId,
        String evaluatorName,
        String department,
        int assignedCount,
        int completedCount,
        int pendingCount,
        double averageScore) {
}
