package greasenbrine.phronomata.plasticity;

import greasenbrine.phronomata.core.Reservoir;
import java.util.Objects;

public final class ValenceLearner {
    private final double learningRate;

    public ValenceLearner(double learningRate) {
        if (!Double.isFinite(learningRate)) {
            throw new IllegalArgumentException("learningRate must be finite");
        }
        this.learningRate = learningRate;
    }

    public double learningRate() {
        return learningRate;
    }

    public void update(Reservoir reservoir, double valence) {
        Objects.requireNonNull(reservoir, "reservoir must not be null");
        if (!Double.isFinite(valence)) {
            throw new IllegalArgumentException("valence must be finite");
        }
        double[][] weights = reservoir.weights();
        double[][] traces = reservoir.eligibilityTraces();
        int size = reservoir.size();
        for (int from = 0; from < size; from++) {
            for (int to = 0; to < size; to++) {
                weights[from][to] += learningRate * valence * traces[from][to];
            }
        }
    }
}
