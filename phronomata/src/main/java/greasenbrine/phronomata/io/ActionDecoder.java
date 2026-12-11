package greasenbrine.phronomata.io;

import greasenbrine.phronomata.core.Reservoir;
import java.util.Objects;

public final class ActionDecoder {
    private final double movementScale;
    private final double threshold;

    public ActionDecoder(double movementScale, double threshold) {
        if (!Double.isFinite(movementScale) || movementScale < 0.0) {
            throw new IllegalArgumentException("movementScale must be finite and non-negative");
        }
        if (!Double.isFinite(threshold) || threshold < 0.0 || threshold > 1.0) {
            throw new IllegalArgumentException("threshold must be finite and in [0, 1]");
        }
        this.movementScale = movementScale;
        this.threshold = threshold;
    }

    public ControlAction decode(Reservoir reservoir, ReservoirLayout layout) {
        Objects.requireNonNull(reservoir, "reservoir must not be null");
        Objects.requireNonNull(layout, "layout must not be null");
        layout.validate(reservoir);

        double sum = 0.0;
        for (int index = layout.outputStart();
             index < layout.outputStart() + layout.outputCount();
             index++) {
            sum += reservoir.node(index).activation();
        }
        double mean = sum / layout.outputCount();
        if (Math.abs(mean) < threshold) {
            return new ControlAction(0.0);
        }
        return new ControlAction(movementScale * mean);
    }
}
