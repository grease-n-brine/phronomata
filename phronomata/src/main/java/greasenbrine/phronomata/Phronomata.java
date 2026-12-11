/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package greasenbrine.phronomata;

import java.util.Random;

import greasenbrine.phronomata.core.Node;
import greasenbrine.phronomata.core.Reservoir;
import greasenbrine.phronomata.experiment.CursorEpisodeResult;
import greasenbrine.phronomata.experiment.CursorTask;
import greasenbrine.phronomata.io.ActionDecoder;
import greasenbrine.phronomata.io.ReservoirLayout;
import greasenbrine.phronomata.plasticity.TraceUpdater;
import greasenbrine.phronomata.plasticity.ValenceLearner;

public final class Phronomata {
    private Phronomata() {
    }

    public static void main(String[] args) {
        int episodeCount = 200;
        int maximumTicks = 40;

        Reservoir frozen = createReservoir(42L);
        CursorTask frozenTask = createTask(frozen);
        printSummary("Frozen weights", run(frozenTask, 42L, episodeCount, maximumTicks, false));

        Reservoir learning = createReservoir(42L);
        CursorTask learningTask = createTask(learning);
        printSummary("Local trace learning", run(learningTask, 42L, episodeCount, maximumTicks, true));
    }

    private static Reservoir createReservoir(long seed) {
        Random random = new Random(seed);
        int size = 12;
        Node[] nodes = new Node[size];
        double[][] weights = new double[size][size];

        for (int index = 0; index < size; index++) {
            double retention = index < 2 ? 0.0 : 0.2 + 0.6 * random.nextDouble();
            double bias = index < 2 ? 0.0 : 0.1 * (random.nextDouble() - 0.5);
            nodes[index] = new Node(index, 1.0, retention, bias);
        }

        for (int from = 0; from < size; from++) {
            for (int to = 0; to < size; to++) {
                weights[from][to] = 0.18 * (2.0 * random.nextDouble() - 1.0);
            }
        }
        return new Reservoir(nodes, weights);
    }

    private static CursorTask createTask(Reservoir reservoir) {
        ReservoirLayout layout = new ReservoirLayout(0, 2, 2, 1);
        ActionDecoder decoder = new ActionDecoder(0.04, 0.05);
        TraceUpdater traceUpdater = new TraceUpdater(0.9);
        ValenceLearner valenceLearner = new ValenceLearner(0.01);
        return new CursorTask(reservoir, layout, decoder, traceUpdater, valenceLearner, 0.05);
    }

    private static EpisodeSummary run(
            CursorTask task,
            long seed,
            int episodeCount,
            int maximumTicks,
            boolean learn) {
        Random random = new Random(seed);
        int successes = 0;
        int steps = 0;
        double totalDistance = 0.0;

        for (int episode = 0; episode < episodeCount; episode++) {
            double initialCursor = 2.0 * random.nextDouble() - 1.0;
            double target = 2.0 * random.nextDouble() - 1.0;
            CursorEpisodeResult result = task.runEpisode(initialCursor, target, maximumTicks, learn);
            if (result.success()) {
                successes++;
            }
            steps += result.steps();
            totalDistance += result.finalDistance();
        }

        return new EpisodeSummary(successes, steps, totalDistance, episodeCount);
    }

    private static void printSummary(String label, EpisodeSummary summary) {
        System.out.printf(
                "%s: success %.1f%%, mean steps %.2f, mean final distance %.3f%n",
                label,
                100.0 * summary.successes() / summary.episodeCount(),
                (double) summary.totalSteps() / summary.episodeCount(),
                summary.totalDistance() / summary.episodeCount());
    }

    private record EpisodeSummary(
            int successes,
            int totalSteps,
            double totalDistance,
            int episodeCount) {
    }
}
