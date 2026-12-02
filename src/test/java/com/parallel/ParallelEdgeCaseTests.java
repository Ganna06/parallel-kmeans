package com.parallel;

import java.util.ArrayList;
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
