package greasenbrine.phronomata.core;

public final class Node {
    private final int id;
    private double gain;
    private double retention;
    private double bias;
    private double potential;
    private double activation;
    private double externalInput;

    public Node(int id, double gain, double retention, double bias) {
        if (retention < 0.0 || retention >= 1.0) {
            throw new IllegalArgumentException("retention must be in [0, 1)");
        }
        this.id = id;
        this.gain = gain;
        this.retention = retention;
        this.bias = bias;
        this.potential = 0.0;
        this.activation = 0.0;
        this.externalInput = 0.0;
    }

    public void injectInput(double value) {
        this.externalInput += value;
    }

    public void clearExternalInput() {
        this.externalInput = 0.0;
    }

    public void reset() {
        potential = 0.0;
        activation = 0.0;
        externalInput = 0.0;
    }

    public void step(double incomingWeightedSum) {
        double drive = incomingWeightedSum + externalInput + bias;
        this.potential = retention * this.potential + (1.0 - retention) * drive;
        this.activation = Math.tanh(gain * this.potential);
        this.externalInput = 0.0;
    }

    public int id() {
        return id;
    }

    public double gain() {
        return gain;
    }

    public double retention() {
        return retention;
    }

    public void setRetention(double retention) {
        if (retention < 0.0 || retention >= 1.0) {
            throw new IllegalArgumentException("retention must be in [0, 1)");
        }
        this.retention = retention;
    }

    public double bias() {
        return bias;
    }

    public void setBias(double bias) {
        this.bias = bias;
    }

    public void setGain(double gain) {
        this.gain = gain;
    }

    public double potential() {
        return potential;
    }

    public double activation() {
        return activation;
    }
}