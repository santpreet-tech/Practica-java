package model;

/**
 * Immutable report row summarizing an evaluator's workload and average score given.
 */
public record EvaluatorSummary(
        String evaluatorId,
        String name,
        String department,
        long assignedCount,
        long completedCount,
        long pendingCount,
        double averageScore) {
}
