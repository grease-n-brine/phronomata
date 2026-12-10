package greasenbrine.phronomata.plasticity;

import greasenbrine.phronomata.core.Reservoir;
import java.util.Objects;

public final class TraceUpdater {
    private final double decay;

    public TraceUpdater(double decay) {
        if (decay < 0.0 || decay > 1.0) {
            throw new IllegalArgumentException("decay must be in [0, 1]");
        }
        this.decay = decay;
    }

    public double decay() {
        return decay;
    }

    public void update(Reservoir reservoir, double[] priorActivations) {
        Objects.requireNonNull(reservoir, "reservoir must not be null");
        Objects.requireNonNull(priorActivations, "priorActivations must not be null");
        int size = reservoir.size();
        if (priorActivations.length != size) {
            throw new IllegalArgumentException(
                    "priorActivations length (" + priorActivations.length
                            + ") must match reservoir size (" + size + ")");
        }
        double[][] traces = reservoir.eligibilityTraces();
        for (int from = 0; from < size; from++) {
            for (int to = 0; to < size; to++) {
                double currentActivation = reservoir.node(to).activation();
                traces[from][to] = decay * traces[from][to]
                        + priorActivations[from] * currentActivation;
            }
        }
    }
}
