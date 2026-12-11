package greasenbrine.phronomata.io;

import greasenbrine.phronomata.core.Reservoir;
import java.util.Objects;

public record ReservoirLayout(int inputStart, int inputCount, int outputStart, int outputCount) {
    public ReservoirLayout {
        if (inputCount < 0 || outputCount < 0) {
            throw new IllegalArgumentException("slice counts must be non-negative");
        }
        if (inputCount == 0 || outputCount == 0) {
            throw new IllegalArgumentException("input and output slices must be non-empty");
        }
        if (inputStart < 0 || outputStart < 0) {
            throw new IllegalArgumentException("slice starts must be non-negative");
        }
    }

    public void validate(Reservoir reservoir) {
        Objects.requireNonNull(reservoir, "reservoir must not be null");
        validateSlice(inputStart, inputCount, reservoir.size(), "input");
        validateSlice(outputStart, outputCount, reservoir.size(), "output");

        int inputEnd = inputStart + inputCount;
        int outputEnd = outputStart + outputCount;
        boolean overlap = inputStart < outputEnd && outputStart < inputEnd;
        if (overlap) {
            throw new IllegalArgumentException("input and output slices must not overlap");
        }
    }

    private static void validateSlice(int start, int count, int size, String name) {
        if (start + count > size) {
            throw new IllegalArgumentException(
                    name + " slice [" + start + ", " + (start + count)
                            + ") exceeds reservoir size " + size);
        }
    }
}
