package com.parallel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Experiments {

    private static final int WARMUP_RUNS = 1;
    private static final int MEASURED_RUNS = 5;

    private static final int[] DATASET_SIZES = {
            10_000, 50_000, 100_000
    };

    private static final int[] THRESHOLDS = {
            256, 512, 1000, 2048
    };

    private static final int[] KS = {
            2, 4, 8
    };

    public static void main(String[] args) {

        System.out.println("\n===== Testing Different Dataset Sizes =====\n");

        List<ExperimentResult> datasetSizeResults = DiffDatasetSizes(DATASET_SIZES);

        printResults(datasetSizeResults);

        System.out.println("\n===== Testing Different K Values =====\n");

        List<ExperimentResult> kResults = DiffKs(KS);

        printResults(kResults);

        System.out.println("\n===== Testing Different Threshold Values =====\n");

        List<ExperimentResult> thresholdResults = DiffThresholds(THRESHOLDS);

        printResults(thresholdResults);
    }

    private static ExperimentResult runBenchmark(int size, int k, int threshold) {

        List<Point> data = DataGenerator.generate(size, 4, 10.0, 42L);

        KMeansConfig config = new KMeansConfig(k, 100, 0.000001, 42L);

        KMeansSequential sequential = new KMeansSequential();

        KMeansParallel parallel = new KMeansParallel(threshold);

        // Warm up the sequential implementation.
        for (int i = 0; i < WARMUP_RUNS; i++) {
            sequential.fit(data, config);
        }

        // Warm up parallel .
        for (int i = 0; i < WARMUP_RUNS; i++) {
            parallel.fit(data, config);
        }

        double sequentialAverage = 0.0;
        double parallelAverage = 0.0;

        double sequentialSSE = 0.0;
        double parallelSSE = 0.0;

        int sequentialIterations = 0;
        int parallelIterations = 0;

        List<List<Long>> sequentialIterationRuns = new ArrayList<>();
        List<List<Long>> parallelIterationRuns = new ArrayList<>();

        for (int i = 0; i < MEASURED_RUNS; i++) {

            KMeansResult sequentialResult;
            KMeansResult parallelResult;

            // Alternate execution order for fair benchmarking.
            if (i % 2 == 0) {
                sequentialResult = sequential.fit(data, config);
                parallelResult = parallel.fit(data, config);
            } else {
                parallelResult = parallel.fit(data, config);
                sequentialResult = sequential.fit(data, config);
            }

            // Verify correctness after every measured run.
            if (!resultsMatch(sequentialResult, parallelResult)) {
                throw new AssertionError(
                        "Parallel result differs from sequential result."
                                + " Dataset size: " + size
                                + ", threshold: " + threshold
                                + ", k: " + k
                                + ", run: " + (i + 1));
            }

            if (i > 0 && (sequentialResult.getIterations() != sequentialIterations
                    || parallelResult.getIterations() != parallelIterations)) {
                throw new AssertionError("Iteration count changed between measured runs.");
            }

            // Collect sequential results.
            sequentialAverage += sequentialResult.getExecutionTimeNanos();
            sequentialSSE = sequentialResult.getSSE();
            sequentialIterations = sequentialResult.getIterations();
            sequentialIterationRuns.add(sequentialResult.getIterationTimesNanos());

            // Collect parallel results.
            parallelAverage += parallelResult.getExecutionTimeNanos();
            parallelSSE = parallelResult.getSSE();
            parallelIterations = parallelResult.getIterations();
            parallelIterationRuns.add(parallelResult.getIterationTimesNanos());
        }

        // Calculate average execution times in milliseconds.
        sequentialAverage /= MEASURED_RUNS * 1_000_000.0;
        parallelAverage /= MEASURED_RUNS * 1_000_000.0;

        List<Double> sequentialIterationTimes = averageIterationTimes(sequentialIterationRuns);
        List<Double> parallelIterationTimes = averageIterationTimes(parallelIterationRuns);

        ExperimentResult experimentResult1 = new ExperimentResult(
                size,
                k,
                threshold,
                sequentialAverage,
                parallelAverage,
                sequentialSSE,
                parallelSSE,
                sequentialIterations,
                parallelIterations,
                sequentialIterationTimes,
                parallelIterationTimes);

        return experimentResult1;

    }

    public static List<ExperimentResult> DiffDatasetSizes(int[] datasetSize) {

        List<ExperimentResult> experimentResults = new ArrayList<>();
        int k = 4; // Fixed k for this experiment
        int threshold = 512; // Fixed threshold for this experiment

        for (int size : datasetSize) {
            experimentResults.add(runBenchmark(size, k, threshold));
        }

        return experimentResults;

    }

    public static List<ExperimentResult> DiffKs(int[] KS) {
        List<ExperimentResult> experimentResults = new ArrayList<>();
        int size = 100_000; // Fixed dataset size for this experiment
        int threshold = 512; // Fixed threshold for this experiment

        for (int k : KS) {
            experimentResults.add(runBenchmark(size, k, threshold));
        }

        return experimentResults;

    }

    public static List<ExperimentResult> DiffThresholds(int[] thresholds) {
        List<ExperimentResult> experimentResults = new ArrayList<>();
        int size = 100_000; // Fixed dataset size for this experiment
        int k = 4; // Fixed number of clusters for this experiment

        for (int threshold : thresholds) {
            experimentResults.add(runBenchmark(size, k, threshold));
        }

        return experimentResults;

    }

    private static boolean approximatelyEqual(double a, double b) {

        if (!Double.isFinite(a) || !Double.isFinite(b)) {
            return false;
        }

        return Math.abs(a - b) <= 1e-9 * Math.max(1.0, Math.max(Math.abs(a), Math.abs(b)));
    }

    private static void printResults(
            List<ExperimentResult> experimentResults) {

        System.out.printf(
                "%-12s %-3s %-10s %-15s %-15s %-10s "
                        + "%-15s %-15s %-12s %-12s %-15s %-15s%n%n",
                "Dataset Size",
                "K",
                "Threshold",
                "Seq Time(ms)",
                "Par Time(ms)",
                "Speedup",
                "Seq SSE",
                "Par SSE",
                "Seq Iters",
                "Par Iters",
                "Seq ms/Iter",
                "Par ms/Iter");

        for (ExperimentResult result : experimentResults) {

            System.out.printf(
                    "%-12d %-3d %-10d %-15.3f %-15.3f %-10.3f "
                            + "%-15.3f %-15.3f %-12d %-12d %-15.3f %-15.3f%n",
                    result.getDatasetSize(),
                    result.getK(),
                    result.getThreshold(),
                    result.getSequentialTime(),
                    result.getParallelTime(),
                    result.getSpeedup(),
                    result.getSequentialSSE(),
                    result.getParallelSSE(),
                    result.getSequentialIterations(),
                    result.getParallelIterations(),
                    result.getSequentialAverageIterationTime(),
                    result.getParallelAverageIterationTime());
        }
    }

    private static boolean resultsMatch(KMeansResult expected, KMeansResult actual) {

        if (expected.getIterations() != actual.getIterations()) {
            return false;
        }

        if (!Arrays.equals(expected.getAssignments(), actual.getAssignments())) {
            return false;
        }

        if (!approximatelyEqual(expected.getSSE(), actual.getSSE())) {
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

            if (!approximatelyEqual(first.getX(), second.getX()) || !approximatelyEqual(first.getY(), second.getY())) {
                return false;
            }
        }

        return true;
    }

    private static List<Double> averageIterationTimes(List<List<Long>> runs) {

        List<Double> averages = new ArrayList<>();

        int maxIterations = 0;

        for (List<Long> run : runs) {
            maxIterations = Math.max(maxIterations, run.size());
        }

        for (int i = 0; i < maxIterations; i++) {

            double total = 0.0;
            int count = 0;

            for (List<Long> run : runs) {

                if (i < run.size()) {
                    total += run.get(i);
                    count++;
                }
            }

            averages.add((total / count) / 1_000_000.0);
        }

        return averages;
    }
}
