package model;

/**
 * Immutable report row representing a ranked poster with its final weighted score.
 */
public record RankedPoster(
        int rank,
        String submissionId,
        String title,
        String category,
        double finalScore,
        int reviewCount) {
}
