package greasenbrine.phronomata.core;

import java.util.Objects;

public final class Reservoir {
    private final Node[] nodes;
    private final double[][] weights;
    private final double[][] eligibilityTraces;

    public Reservoir(Node[] nodes, double[][] weights) {
        this.nodes = Objects.requireNonNull(nodes, "nodes must not be null");
        if (nodes.length == 0) {
            throw new IllegalArgumentException("Reservoir must contain at least one node");
        }
        int n = nodes.length;
        this.weights = validateSquareMatrix(weights, n, "weights");
        this.eligibilityTraces = new double[n][n];
    }

    public int size() {
        return nodes.length;
    }

    public Node node(int index) {
        return nodes[index];
    }

    public double[][] weights() {
        return weights;
    }

    public double[][] eligibilityTraces() {
        return eligibilityTraces;
    }

    public void injectInput(int index, double value) {
        validateIndex(index);
        nodes[index].injectInput(value);
    }

    public void injectInputs(int startIndex, double[] values) {
        Objects.requireNonNull(values, "values must not be null");
        if (startIndex < 0 || startIndex + values.length > nodes.length) {
            throw new IllegalArgumentException(
                    "Input slice [" + startIndex + ", " + (startIndex + values.length)
                            + ") exceeds reservoir size " + nodes.length);
        }
        for (int i = 0; i < values.length; i++) {
            nodes[startIndex + i].injectInput(values[i]);
        }
    }

    public void reset() {
        for (Node node : nodes) {
            node.reset();
        }
        clearEligibilityTraces();
    }

    public void tick() {
        int n = nodes.length;
        double[] priorActivations = new double[n];
        for (int i = 0; i < n; i++) {
            priorActivations[i] = nodes[i].activation();
        }
        for (int to = 0; to < n; to++) {
            double incomingWeightedSum = 0.0;
            for (int from = 0; from < n; from++) {
                incomingWeightedSum += priorActivations[from] * weights[from][to];
            }
            nodes[to].step(incomingWeightedSum);
        }
    }

    public void clearEligibilityTraces() {
        for (double[] eligibilityTrace : eligibilityTraces) {
            for (int to = 0; to < eligibilityTrace.length; to++) {
                eligibilityTrace[to] = 0.0;
            }
        }
    }

    private void validateIndex(int index) {
        if (index < 0 || index >= nodes.length) {
            throw new IndexOutOfBoundsException("Node index out of bounds: " + index + " for size " + nodes.length);
        }
    }

    private static double[][] validateSquareMatrix(double[][] matrix, int expectedSize, String name) {
        Objects.requireNonNull(matrix, name + " must not be null");
        if (matrix.length != expectedSize) {
            throw new IllegalArgumentException(
                    name + " row count (" + matrix.length + ") must match node count (" + expectedSize + ")");
        }
        for (int i = 0; i < expectedSize; i++) {
            if (matrix[i] == null || matrix[i].length != expectedSize) {
                throw new IllegalArgumentException(
                        name + " must be a square " + expectedSize + "x" + expectedSize + " matrix");
            }
        }
        return matrix;
    }
}
