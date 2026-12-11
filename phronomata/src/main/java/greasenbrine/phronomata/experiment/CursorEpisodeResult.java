package greasenbrine.phronomata.experiment;

public record CursorEpisodeResult(
        double initialCursor,
        double target,
        int steps,
        double finalDistance,
        boolean success) {
}
