package greasenbrine.phronomata.experiment;

import greasenbrine.phronomata.core.Reservoir;
import greasenbrine.phronomata.io.ActionDecoder;
import greasenbrine.phronomata.io.ControlAction;
import greasenbrine.phronomata.io.ReservoirLayout;
import greasenbrine.phronomata.plasticity.TraceUpdater;
import greasenbrine.phronomata.plasticity.ValenceLearner;
import java.util.Objects;

public final class CursorTask {
    private final Reservoir reservoir;
    private final ReservoirLayout layout;
    private final ActionDecoder decoder;
    private final TraceUpdater traceUpdater;
    private final ValenceLearner valenceLearner;
    private final double successTolerance;

    public CursorTask(
            Reservoir reservoir,
            ReservoirLayout layout,
            ActionDecoder decoder,
            TraceUpdater traceUpdater,
            ValenceLearner valenceLearner,
            double successTolerance) {
        this.reservoir = Objects.requireNonNull(reservoir, "reservoir must not be null");
        this.layout = Objects.requireNonNull(layout, "layout must not be null");
        this.decoder = Objects.requireNonNull(decoder, "decoder must not be null");
        this.traceUpdater = Objects.requireNonNull(traceUpdater, "traceUpdater must not be null");
        this.valenceLearner = Objects.requireNonNull(valenceLearner, "valenceLearner must not be null");
        if (!Double.isFinite(successTolerance) || successTolerance < 0.0) {
            throw new IllegalArgumentException("successTolerance must be finite and non-negative");
        }
        layout.validate(reservoir);
        this.successTolerance = successTolerance;
    }

    public CursorEpisodeResult runEpisode(double initialCursor, double target, int maximumTicks, boolean learn) {
        validatePosition(initialCursor, "initialCursor");
        validatePosition(target, "target");
        if (maximumTicks < 1) {
            throw new IllegalArgumentException("maximumTicks must be at least 1");
        }

        reservoir.reset();
        double cursor = initialCursor;

        for (int tick = 1; tick <= maximumTicks; tick++) {
            reservoir.injectInputs(layout.inputStart(), new double[]{cursor, target});

            double[] priorActivations = new double[reservoir.size()];
            for (int index = 0; index < reservoir.size(); index++) {
                priorActivations[index] = reservoir.node(index).activation();
            }

            reservoir.tick();
            traceUpdater.update(reservoir, priorActivations);

            ControlAction action = decoder.decode(reservoir, layout);
            cursor = clamp(cursor + action.cursorDeltaX());

            if (Math.abs(cursor - target) <= successTolerance) {
                if (learn) {
                    valenceLearner.update(reservoir, 1.0);
                }
                reservoir.clearEligibilityTraces();
                return new CursorEpisodeResult(initialCursor, target, tick,
                        Math.abs(cursor - target), true);
            }
        }

        if (learn) {
            valenceLearner.update(reservoir, -1.0);
        }
        reservoir.clearEligibilityTraces();
        return new CursorEpisodeResult(initialCursor, target, maximumTicks,
                Math.abs(cursor - target), false);
    }

    private static void validatePosition(double position, String name) {
        if (!Double.isFinite(position) || position < -1.0 || position > 1.0) {
            throw new IllegalArgumentException(name + " must be finite and in [-1, 1]");
        }
    }

    private static double clamp(double value) {
        return Math.max(-1.0, Math.min(1.0, value));
    }
}
