package com.parallel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ParallelVerification {

        private static final double EPSILON = 1e-7;

        public static void main(String[] args) {

                // First, test the original small dataset.
                List<Point> smallData = Arrays.asList(
                                new Point(1, 1),
                                new Point(2, 2),
                                new Point(3, 3),
                                new Point(9, 9),
                                new Point(10, 10),
                                new Point(11, 11));

                KMeansConfig smallConfig = new KMeansConfig(2, 100, 0.000001, 42L);

                System.out.println("===== SMALL DATASET =====");
                verifyDataset(smallData, smallConfig);

                // Test a larger dataset.
                List<Point> mediumData = generateDataset(1000);

                KMeansConfig mediumConfig = new KMeansConfig(4, 100, 0.000001, 42L);

                System.out.println("\n===== 1,000 POINTS =====");
                verifyDataset(mediumData, mediumConfig);

                // Test an even larger dataset.
                List<Point> largeData = generateDataset(10000);

                KMeansConfig largeConfig = new KMeansConfig(4, 100, 0.000001, 42L);

                System.out.println("\n===== 10,000 POINTS =====");
                verifyDataset(largeData, largeConfig);

                System.out.println(
                                "\nALL PARALLEL VERIFICATION CHECKS PASSED!");
        }

        private static List<Point> generateDataset(int size) {

                List<Point> data = new ArrayList<>();

                double[][] centers = {
                                { 10, 10 },
                                { 100, 10 },
                                { 10, 100 },
                                { 100, 100 }
                };

                for (int i = 0; i < size; i++) {

                        int cluster = i % 4;

                        double x = centers[cluster][0] + (i % 25) * 0.1;
                        double y = centers[cluster][1] + (i % 31) * 0.1;

                        data.add(new Point(x, y));
                }

                return data;
        }

        private static void verifyDataset(
                        List<Point> data,
                        KMeansConfig config) {

                KMeansResult sequential = new KMeansSequential().fit(data, config);

                System.out.println(
                                "Dataset size: " + data.size());

                System.out.println(
                                "Sequential SSE: " + sequential.getSSE());

                int[] thresholds = { 1, 64, 1000 };

                for (int threshold : thresholds) {

                        KMeansParallel parallel = new KMeansParallel(threshold);

                        KMeansResult result = parallel.fit(data, config);

                        verifyResults(sequential, result);

                        System.out.println(
                                        "[PASS] Threshold " + threshold
                                                        + " matches sequential results.");

                        System.out.println(
                                        "Parallel SSE: " + result.getSSE());

                        System.out.println(
                                        "Parallel execution time (ms): "
                                                        + result.getExecutionTimeNanos() / 1_000_000.0);
                }
        }

        private static void verifyResults(
                        KMeansResult sequential,
                        KMeansResult parallel) {

                if (sequential.getCentroids().size() != parallel.getCentroids().size()) {

                        throw new AssertionError("Centroid count mismatch.");
                }

                for (int i = 0; i < sequential.getCentroids().size(); i++) {

                        Point expected = sequential.getCentroids().get(i);
                        Point actual = parallel.getCentroids().get(i);

                        if (Math.abs(expected.getX() - actual.getX()) > EPSILON
                                        || Math.abs(expected.getY() - actual.getY()) > EPSILON) {

                                throw new AssertionError(
                                                "Centroid mismatch at index " + i);
                        }
                }

                if (!Arrays.equals(
                                sequential.getAssignments(),
                                parallel.getAssignments())) {

                        throw new AssertionError("Assignment mismatch.");
                }

                if (Math.abs(
                                sequential.getSSE() - parallel.getSSE()) > EPSILON) {

                        throw new AssertionError("SSE mismatch.");
                }

                if (sequential.getIterations() != parallel.getIterations()) {

                        throw new AssertionError("Iteration count mismatch.");
                }
        }
}
