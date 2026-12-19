package model;

/**
 * Immutable report row for a ranked research poster result.
 */
public record RankedPosterRow(
        int rank,
        String submissionId,
        String title,
        String category,
        double finalScore,
        int reviewCount) {
}
