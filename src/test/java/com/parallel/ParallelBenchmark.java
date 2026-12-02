package com.parallel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class ParallelBenchmark {

    private static final int WARMUP_RUNS = 1;
    private static final int MEASURED_RUNS = 5;

    private static final int[] DATASET_SIZES = {
            10_000, 50_000, 100_000
    };

    private static final int[] THRESHOLDS = {
            256, 512, 1000, 2048
    };

    public static void main(String[] args) {

        System.out.println("========== K-MEANS PERFORMANCE BENCHMARK ==========");
        System.out.println("Warm-up runs: " + WARMUP_RUNS);
        System.out.println("Measured runs: " + MEASURED_RUNS);

        for (int size : DATASET_SIZES) {
            runBenchmark(size);
        }

        System.out.println("\n========== BENCHMARK COMPLETED ==========");
    }

    private static void runBenchmark(int size) {

        System.out.println("\n==========================================");
        System.out.println("DATASET SIZE: " + size);
        System.out.println("==========================================");

        List<Point> data = generateDataset(size);

        KMeansConfig config = new KMeansConfig(4, 100, 0.000001, 42L);

        KMeansSequential sequential = new KMeansSequential();

        // Warm up the sequential implementation.
        for (int i = 0; i < WARMUP_RUNS; i++) {
            sequential.fit(data, config);
        }

        // Warm up every parallel threshold.
        for (int threshold : THRESHOLDS) {
            KMeansParallel parallel = new KMeansParallel(threshold);

            for (int i = 0; i < WARMUP_RUNS; i++) {
                parallel.fit(data, config);
            }
        }

        // Measure sequential execution time.
        double sequentialAverage = 0.0;
        KMeansResult sequentialResult = null;

        for (int i = 0; i < MEASURED_RUNS; i++) {
            sequentialResult = sequential.fit(data, config);
            sequentialAverage += sequentialResult.getExecutionTimeNanos();
        }

        sequentialAverage /= MEASURED_RUNS;

        System.out.printf(
                "Sequential average: %.3f ms%n",
                sequentialAverage / 1_000_000.0);

        System.out.println("\nParallel results:");
        System.out.printf(
                "%-12s %-20s %-15s %-15s%n",
                "Threshold", "Average Time (ms)", "Speedup", "Correctness");

        // Measure each parallel threshold.
        for (int threshold : THRESHOLDS) {

            KMeansParallel parallel = new KMeansParallel(threshold);

            double parallelAverage = 0.0;
            KMeansResult parallelResult = null;

            for (int i = 0; i < MEASURED_RUNS; i++) {
                parallelResult = parallel.fit(data, config);
                parallelAverage += parallelResult.getExecutionTimeNanos();
            }

            parallelAverage /= MEASURED_RUNS;

            boolean matches = resultsMatch(
                    sequentialResult,
                    parallelResult);

            double parallelMillis = parallelAverage / 1_000_000.0;
            double sequentialMillis = sequentialAverage / 1_000_000.0;
            double speedup = sequentialAverage / parallelAverage;

            System.out.printf(
                    "%-12d %-20.3f %-15.3fx %-15s%n",
                    threshold,
                    parallelMillis,
                    speedup,
                    matches ? "PASS" : "FAIL");

            if (!matches) {
                throw new AssertionError(
                        "Parallel result differs from sequential result. "
                                + "Dataset size: " + size
                                + ", threshold: " + threshold);
            }
        }
    }

    private static List<Point> generateDataset(int size) {

        List<Point> data = new ArrayList<>(size);
        Random random = new Random(42L);

        double[][] centers = {
                { 10, 10 },
                { 100, 10 },
                { 10, 100 },
                { 100, 100 }
        };

        for (int i = 0; i < size; i++) {

            int cluster = i % centers.length;

            double x = centers[cluster][0]
                    + random.nextGaussian() * 10;

            double y = centers[cluster][1]
                    + random.nextGaussian() * 10;

            data.add(new Point(x, y));
        }

        return data;
    }

    private static boolean resultsMatch(
            KMeansResult expected,
            KMeansResult actual) {

        if (expected.getIterations() != actual.getIterations()) {
            return false;
        }

        if (!Arrays.equals(
                expected.getAssignments(),
                actual.getAssignments())) {
            return false;
        }

        if (Math.abs(expected.getSSE() - actual.getSSE()) > 0.000001) {
            return false;
        }

        List<Point> expectedCentroids = expected.getCentroids();
        List<Point> actualCentroids = actual.getCentroids();

        if (expectedCentroids.size() != actualCentroids.size()) {
            return false;
        }

        for (int i = 0; i < expectedCentroids.size(); i++) {

            Point first = expectedCentroids.get(i);
            Point second = actualCentroids.get(i);

            if (Math.abs(first.getX() - second.getX()) > 0.000001
                    || Math.abs(first.getY() - second.getY()) > 0.000001) {
                return false;
            }
        }

        return true;
    }
}
