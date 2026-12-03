package com.parallel;

import java.util.Arrays;
import java.util.List;

public class ParallelEdgeCaseTests {

    private static final double EPSILON = 1e-7;

    public static void main(String[] args) {

        System.out.println("===== PARALLEL EDGE-CASE TESTS =====");

        testSingleCluster();
        testDuplicatePoints();
        testNegativeCoordinates();
        testMaximumIterations();
        testZeroTolerance();
        testSinglePoint();
        testSymmetricDataset();
        testGuaranteedEmptyCluster();
        testReseedingStoppingCondition();
        testInvalidInputs();
        testGeneratedDataAndTiming();

        System.out.println("\nALL EDGE-CASE TESTS PASSED!");
    }

    private static void testSingleCluster() {

        List<Point> data = Arrays.asList(
                new Point(1, 2),
                new Point(3, 4),
                new Point(5, 6));

        verify(
                "K = 1",
                data,
                new KMeansConfig(1, 100, 0.000001, 42L));
    }

    private static void testDuplicatePoints() {

        List<Point> data = Arrays.asList(
                new Point(1, 1),
                new Point(1, 1),
                new Point(2, 2),
                new Point(2, 2),
                new Point(8, 8),
                new Point(8, 8));

        verify(
                "Duplicate points",
                data,
                new KMeansConfig(3, 100, 0.000001, 42L));
    }

    private static void testNegativeCoordinates() {

        List<Point> data = Arrays.asList(
                new Point(-10, -10),
                new Point(-9, -9),
                new Point(-8, -8),
                new Point(8, 8),
                new Point(9, 9),
                new Point(10, 10));

        verify(
                "Negative coordinates",
                data,
                new KMeansConfig(2, 100, 0.000001, 42L));
    }

    private static void testMaximumIterations() {

        List<Point> data = Arrays.asList(
                new Point(0, 0),
                new Point(2, 2),
                new Point(4, 4),
                new Point(8, 8),
                new Point(10, 10),
                new Point(12, 12));

        verify(
                "Maximum iterations = 1",
                data,
                new KMeansConfig(2, 1, 0.0, 42L));
    }

    private static void testZeroTolerance() {

        List<Point> data = Arrays.asList(
                new Point(1, 1),
                new Point(2, 2),
                new Point(3, 3),
                new Point(9, 9),
                new Point(10, 10),
                new Point(11, 11));

        verify(
                "Zero tolerance",
                data,
                new KMeansConfig(2, 100, 0.0, 42L));
    }

    private static void testSinglePoint() {

        List<Point> data = Arrays.asList(
                new Point(5, -3));

        verify(
                "Single point",
                data,
                new KMeansConfig(1, 100, 0.000001, 42L));
    }

    private static void testSymmetricDataset() {

        List<Point> data = Arrays.asList(
                new Point(0, 0),
                new Point(2, 0),
                new Point(1, 1),
                new Point(1, -1),
                new Point(-2, 0),
                new Point(4, 0));

        verify(
                "Symmetric dataset (empty-cluster stress case)",
                data,
                new KMeansConfig(3, 100, 0.000001, 42L));
    }

    private static void testGuaranteedEmptyCluster() {
        List<Point> data = List.of(new Point(12, 0), new Point(18, 0),
                new Point(3, 0), new Point(2, 0), new Point(17, 0),
                new Point(0, 0), new Point(19, 0), new Point(9, 0));
        KMeansConfig config = new KMeansConfig(4, 3, 0.001, 5380L);
        verify("Guaranteed empty cluster", data, config);
        KMeansResult result = new KMeansParallel(2).fit(data, config);
        if (!result.getCentroids().get(3).equals(new Point(0, 0))
                || Math.abs(result.getSSE() - 8.38888888888889) > EPSILON
                || result.getIterations() != 3) {
            throw new AssertionError("Unexpected reseeding result.");
        }
    }

    private static void testReseedingStoppingCondition() {
        List<Point> data = List.of(new Point(5, 8), new Point(2, 3),
                new Point(9, 2), new Point(1, 1), new Point(1, 2),
                new Point(7, 4), new Point(9, 3), new Point(7, 1));
        KMeansConfig config = new KMeansConfig(4, 10, 3.95, 1957L);
        verify("No premature stop after reseeding", data, config);
        KMeansResult result = new KMeansParallel(2).fit(data, config);
        if (result.getIterations() != 3
                || Math.abs(result.getSSE() - 7.333333333333334) > EPSILON) {
            throw new AssertionError("Premature convergence after reseeding.");
        }
    }

    private static void testInvalidInputs() {
        KMeans parallel = new KMeansParallel(2);
        KMeansConfig config = new KMeansConfig(2, 100, 0.001, 42L);
        List<Point> data = List.of(new Point(1, 1), new Point(2, 2));
        expectInvalid(() -> parallel.fit(null, config));
        expectInvalid(() -> parallel.fit(List.of(), config));
        expectInvalid(() -> parallel.fit(data, null));
        expectInvalid(() -> parallel.fit(Arrays.asList(new Point(1, 1), null), config));
        expectInvalid(() -> parallel.fit(List.of(new Point(1, 1), new Point(1, 1)), config));
        expectInvalid(() -> new KMeansParallel(0));
        System.out.println("[PASS] Invalid inputs");
    }

    private static void expectInvalid(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expected IllegalArgumentException.");
    }

    private static void testGeneratedDataAndTiming() {
        List<Point> data = DataGenerator.generate(1000, 4, 3.0, 42L);
        for (int k : new int[] {2, 4, 8}) {
            KMeansConfig config = new KMeansConfig(k, 100, 0.001, 42L);
            KMeansResult seq = new KMeansSequential().fit(data, config);
            KMeansResult par = new KMeansParallel(64).fit(data, config);
            compareResults(seq, par, "Generated data K=" + k);
            checkTiming(seq);
            checkTiming(par);
        }
        System.out.println("[PASS] Shared generator and iteration timing");
    }

    private static void checkTiming(KMeansResult result) {
        List<Long> times = result.getIterationTimesNanos();
        if (times.size() != result.getIterations()) {
            throw new AssertionError("Iteration timing count mismatch.");
        }
        long total = 0;
        for (long time : times) {
            if (time < 0) throw new AssertionError("Negative iteration time.");
            total += time;
        }
        if (total > result.getExecutionTimeNanos()) {
            throw new AssertionError("Iteration times exceed overall time.");
        }
    }

    private static void verify(
            String testName,
            List<Point> data,
            KMeansConfig config) {

        KMeansResult sequential = new KMeansSequential().fit(data, config);

        int[] thresholds = { 1, 2, 1000 };

        for (int threshold : thresholds) {

            KMeansResult parallel = new KMeansParallel(threshold).fit(data, config);

            compareResults(sequential, parallel, testName);

        }

        System.out.println("[PASS] " + testName);
    }

    private static void compareResults(
            KMeansResult sequential,
            KMeansResult parallel,
            String testName) {

        if (sequential.getCentroids().size() != parallel.getCentroids().size()) {

            throw new AssertionError(
                    testName + ": centroid count mismatch.");
        }

        for (int i = 0; i < sequential.getCentroids().size(); i++) {

            Point expected = sequential.getCentroids().get(i);
            Point actual = parallel.getCentroids().get(i);

            if (Math.abs(expected.getX() - actual.getX()) > EPSILON
                    || Math.abs(expected.getY() - actual.getY()) > EPSILON) {

                throw new AssertionError(
                        testName + ": centroid mismatch at index " + i);
            }
        }

        if (!Arrays.equals(
                sequential.getAssignments(),
                parallel.getAssignments())) {

            throw new AssertionError(
                    testName + ": assignment mismatch.");
        }

        if (Math.abs(
                sequential.getSSE() - parallel.getSSE()) > EPSILON) {

            throw new AssertionError(
                    testName + ": SSE mismatch.");
        }

        if (sequential.getIterations() != parallel.getIterations()) {

            throw new AssertionError(
                    testName + ": iteration count mismatch.");
        }
    }
}
