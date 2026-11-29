
package com.parallel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public class ManualTests {

    private static int passedTests = 0;
    private static int failedTests = 0;

    public static void main(String[] args) {

        testPoint();
        testCluster();
        testConfig();
        testResult();
        testValidator();
        testDataGenerator();
        testInitializer();
        testSequential();
        testReproducibility();
        testSyntheticDataset();
        testEdgeCases();
        testEmptyClusterReseeding();
        testIterationTiming();

        System.out.println("\n========================================");
        System.out.println("TEST SUMMARY");
        System.out.println("========================================");

        System.out.println("Total Tests: " +
                (passedTests + failedTests));

        System.out.println("Passed Tests: " + passedTests);
        System.out.println("Failed Tests: " + failedTests);

        if (failedTests == 0) {
            System.out.println("ALL CHECKS PASSED SUCCESSFULLY!");
        } else {
            System.out.println("SOME CHECKS FAILED!");
        }

        System.out.println("========================================");
    }



    private static void check(String testName, boolean condition) {

        if (condition) {
            passedTests++;
            System.out.println("[PASS] " + testName);
        } else {
            failedTests++;
            System.out.println("[FAIL] " + testName);
        }
    }


    private static boolean approximatelyEqual(double a, double b) {

        return Math.abs(a - b) <=
                1e-9 * Math.max(1.0,
                        Math.max(Math.abs(a), Math.abs(b)));
    }


    private static void expectException(
            String testName, Runnable action) {

        try {
            action.run();
            check(testName, false);

        } catch (IllegalArgumentException e) {
            check(testName, true);
        }
    }


    private static void testPoint() {

        System.out.println("\n===== Point Test =====");

        Point p1 = new Point(3, 2);
        Point p2 = new Point(6, 6);
        Point p3 = new Point(3, 2);

        check("Get X", p1.getX() == 3.0);
        check("Get Y", p1.getY() == 2.0);

        check("Squared Distance",
                p1.distanceSquared(p2) == 25.0);

        check("Same Point Distance",
                p1.distanceSquared(p1) == 0.0);

        check("Equal Points", p1.equals(p3));

        check("Equal Hash Codes",
                p1.hashCode() == p3.hashCode());

        check("Different Points", !p1.equals(p2));

        check("Null Equality", !p1.equals(null));

        Point zero1 = new Point(0.0, 0.0);
        Point zero2 = new Point(-0.0, -0.0);

        check("Zero Equality", zero1.equals(zero2));

        check("Zero Hash Equality",
                zero1.hashCode() == zero2.hashCode());

        List<Point> points = List.of(
                new Point(2, 3),
                new Point(2, 3),
                new Point(5, 6),
                new Point(5, 6),
                new Point(7, 8)
        );

        check("Unique Points",
                new HashSet<>(points).size() == 3);

        expectException("Reject NaN Coordinate",
                () -> new Point(Double.NaN, 2));

        expectException("Reject Infinite Coordinate",
                () -> new Point(2, Double.POSITIVE_INFINITY));
    }


    private static void testCluster() {

        System.out.println("\n===== Cluster Test =====");

        Cluster cluster = new Cluster(new Point(2, 3));

        check("Initial Cluster Size", cluster.size() == 0);

        check("Initial Centroid",
                cluster.getCentroid().equals(new Point(2, 3)));

        cluster.addPoint(new Point(1, 2));
        cluster.addPoint(new Point(3, 4));
        cluster.addPoint(new Point(5, 6));

        check("Size After Adding Points",
                cluster.size() == 3);

        Point mean = cluster.calculateMean();

        check("Correct Mean",
                mean.equals(new Point(3, 4)));

        check("Calculate Mean Does Not Change Centroid",
                cluster.getCentroid().equals(new Point(2, 3)));

        cluster.setCentroid(mean);

        check("Updated Centroid",
                cluster.getCentroid().equals(new Point(3, 4)));

        cluster.clearPoints();

        check("Clear Cluster Points",
                cluster.size() == 0);

        check("Centroid Preserved After Clearing",
                cluster.getCentroid().equals(new Point(3, 4)));

        check("Empty Cluster Mean Fallback",
                cluster.calculateMean().equals(new Point(3, 4)));
    }


    private static void testConfig() {

        System.out.println("\n===== Configuration Test =====");

        KMeansConfig config =
                new KMeansConfig(3, 100, 0.001, 42);

        check("K Value", config.getK() == 3);

        check("Maximum Iterations",
                config.getMaxIterations() == 100);

        check("Tolerance",
                config.getTolerance() == 0.001);

        check("Seed", config.getSeed() == 42);

        expectException("Reject Zero K",
                () -> new KMeansConfig(0, 100, 0.001, 42));

        expectException("Reject Negative K",
                () -> new KMeansConfig(-1, 100, 0.001, 42));

        expectException("Reject Zero Maximum Iterations",
                () -> new KMeansConfig(3, 0, 0.001, 42));

        expectException("Reject Negative Tolerance",
                () -> new KMeansConfig(3, 100, -0.001, 42));

        expectException("Reject NaN Tolerance",
                () -> new KMeansConfig(3, 100, Double.NaN, 42));

        expectException("Reject Infinite Tolerance",
                () -> new KMeansConfig(
                        3, 100, Double.POSITIVE_INFINITY, 42));

        KMeansConfig zeroTolerance =
                new KMeansConfig(3, 100, 0.0, 42);

        check("Accept Zero Tolerance",
                zeroTolerance.getTolerance() == 0.0);
    }


    private static void testResult() {

        System.out.println("\n===== Result Test =====");

        List<Point> centroids = new ArrayList<>(List.of(
                new Point(2, 3),
                new Point(10, 11)
        ));

        int[] assignments = {0, 0, 1, 1, 0};

        KMeansResult result = new KMeansResult(
                centroids,
                assignments,
                12,
                16.0,
                5000000L
        );

        check("Number of Centroids",
                result.getCentroids().size() == 2);

        check("Assignments",
                Arrays.equals(
                        result.getAssignments(),
                        new int[]{0, 0, 1, 1, 0}));

        check("Iterations", result.getIterations() == 12);

        check("SSE Value", result.getSSE() == 16.0);

        check("Execution Time",
                result.getExecutionTimeNanos() == 5000000L);

        

        centroids.clear();
        assignments[0] = 99;

        check("Centroids Defensive Copy",
                result.getCentroids().size() == 2);

        check("Assignments Constructor Defensive Copy",
                result.getAssignments()[0] == 0);

        

        int[] returnedAssignments = result.getAssignments();
        returnedAssignments[0] = 99;

        check("Assignments Getter Defensive Copy",
                result.getAssignments()[0] == 0);

        try {
            result.getCentroids().clear();

            check("Unmodifiable Centroids List", false);

        } catch (UnsupportedOperationException e) {

            check("Unmodifiable Centroids List", true);
        }
    }
    

    private static void testValidator() {

        System.out.println("\n===== Validator Test =====");

        List<Point> data = List.of(
                new Point(2, 3),
                new Point(2, 3),
                new Point(5, 6),
                new Point(5, 6),
                new Point(7, 8)
        );

        KMeansConfig config =
                new KMeansConfig(3, 100, 0.001, 42);

        try {

            KMeansValidator.validate(data, config);

            check("Valid Dataset and Configuration", true);

        } catch (IllegalArgumentException e) {

            check("Valid Dataset and Configuration", false);
        }

        check("Original Dataset Preserved",
                data.size() == 5);

        expectException("Reject K Greater Than Unique Points",
                () -> KMeansValidator.validate(
                        data,
                        new KMeansConfig(4, 100, 0.001, 42)));

        expectException("Reject Null Dataset",
                () -> KMeansValidator.validate(null, config));

        expectException("Reject Empty Dataset",
                () -> KMeansValidator.validate(List.of(), config));

        expectException("Reject Null Configuration",
                () -> KMeansValidator.validate(data, null));

        List<Point> nullData = new ArrayList<>(data);
        nullData.add(null);

        expectException("Reject Null Point",
                () -> KMeansValidator.validate(nullData, config));
    }


    private static void testDataGenerator() {

        System.out.println("\n===== Data Generator Test =====");

        List<Point> data =
                DataGenerator.generate(1000, 4, 2.0, 42);

        check("Correct Dataset Size", data.size() == 1000);

        boolean finiteCoordinates = true;

        for (Point point : data) {

            if (!Double.isFinite(point.getX()) ||
                    !Double.isFinite(point.getY())) {

                finiteCoordinates = false;
                break;
            }
        }

        check("Finite Generated Coordinates", finiteCoordinates);

        List<Point> data2 =
                DataGenerator.generate(1000, 4, 2.0, 42);

        check("Same Seed Produces Same Dataset",
                data.equals(data2));

        List<Point> data3 =
                DataGenerator.generate(1000, 4, 2.0, 43);

        check("Different Seed Produces Different Dataset",
                !data.equals(data3));

        List<Point> unevenData =
                DataGenerator.generate(10, 3, 2.0, 42);

        check("Uneven Distribution Total Size",
                unevenData.size() == 10);

        check("Single Point Dataset",
                DataGenerator.generate(1, 1, 2.0, 42).size() == 1);

        expectException("Reject Zero Points",
                () -> DataGenerator.generate(0, 3, 2.0, 42));

        expectException("Reject Zero Blobs",
                () -> DataGenerator.generate(100, 0, 2.0, 42));

        expectException("Reject Too Many Blobs",
                () -> DataGenerator.generate(3, 5, 2.0, 42));

        expectException("Reject Zero Spread",
                () -> DataGenerator.generate(100, 3, 0.0, 42));

        expectException("Reject Negative Spread",
                () -> DataGenerator.generate(100, 3, -2.0, 42));

        expectException("Reject NaN Spread",
                () -> DataGenerator.generate(
                        100, 3, Double.NaN, 42));

        expectException("Reject Infinite Spread",
                () -> DataGenerator.generate(
                        100, 3, Double.POSITIVE_INFINITY, 42));
    }


    private static void testInitializer() {

        System.out.println("\n===== Initializer Test =====");

        List<Point> data = new ArrayList<>(List.of(
                new Point(2, 3),
                new Point(5, 6),
                new Point(2, 3),
                new Point(7, 8),
                new Point(10, 12),
                new Point(5, 6)
        ));

        List<Point> originalData = List.copyOf(data);

        KMeansConfig config =
                new KMeansConfig(3, 100, 0.001, 42);

        KMeansValidator.validate(data, config);

        List<Point> centroids =
                KMeansInitializer.initialize(data, config);

        check("Correct Number of Initial Centroids",
                centroids.size() == config.getK());

        check("Unique Initial Centroids",
                new HashSet<>(centroids).size() == config.getK());

        check("Centroids Belong to Dataset",
                originalData.containsAll(centroids));

        List<Point> centroids2 =
                KMeansInitializer.initialize(data, config);

        check("Reproducible Initialization",
                centroids.equals(centroids2));

        check("Original Dataset Unchanged",
                data.equals(originalData));

        check("Original Dataset Size Preserved",
                data.size() == 6);
    }


    private static void testSequential() {

        System.out.println("\n===== Sequential K-Means Test =====");

        List<Point> data = List.of(
                new Point(1, 1),
                new Point(2, 2),
                new Point(3, 3),
                new Point(9, 9),
                new Point(10, 10),
                new Point(11, 11)
        );

        KMeansConfig config =
                new KMeansConfig(2, 100, 0.001, 42);

        KMeans algorithm = new KMeansSequential();

        KMeansResult result = algorithm.fit(data, config);

        printResult(result);

        check("Correct Number of Centroids",
                result.getCentroids().size() == 2);

        check("Expected First Group Centroid",
                result.getCentroids().contains(new Point(2, 2)));

        check("Expected Second Group Centroid",
                result.getCentroids().contains(new Point(10, 10)));

        check("Expected SSE = 8",
                approximatelyEqual(result.getSSE(), 8.0));

        check("Correct Assignments",
                verifyAssignments(data, result));

        check("Correct SSE Calculation",
                verifySSE(data, result));

        check("Centroids Equal Cluster Means",
                verifyCentroidMeans(data, result));

        check("Valid Iteration Count",
                result.getIterations() >= 1 &&
                result.getIterations() <= config.getMaxIterations());

        check("Valid Execution Time",
                result.getExecutionTimeNanos() >= 0);
    }


    private static void testReproducibility() {

        System.out.println("\n===== Reproducibility Test =====");

        List<Point> data = new ArrayList<>(
                DataGenerator.generate(1000, 4, 2.0, 42));

        List<Point> originalData = List.copyOf(data);

        KMeansConfig config =
                new KMeansConfig(4, 100, 0.001, 42);

        KMeans algorithm = new KMeansSequential();

        KMeansResult result1 = algorithm.fit(data, config);
        KMeansResult result2 = algorithm.fit(data, config);

        check("Same Final Centroids",
                result1.getCentroids().equals(
                        result2.getCentroids()));

        check("Same Final Assignments",
                Arrays.equals(
                        result1.getAssignments(),
                        result2.getAssignments()));

        check("Same SSE",
                result1.getSSE() == result2.getSSE());

        check("Same Iteration Count",
                result1.getIterations() == result2.getIterations());

        check("Original Dataset Not Modified",
                data.equals(originalData));
    }


    private static void testSyntheticDataset() {

        System.out.println("\n===== Synthetic Dataset Test =====");

        int[] datasetSizes = {1000, 10000};

        KMeans algorithm = new KMeansSequential();

        for (int size : datasetSizes) {

            System.out.println("\nDataset Size: " + size);

            List<Point> data =
                    DataGenerator.generate(size, 4, 2.0, 42);

            KMeansConfig config =
                    new KMeansConfig(4, 100, 0.001, 42);

            KMeansResult result = algorithm.fit(data, config);

            printResult(result);

            check("Correct Dataset Size",
                    data.size() == size);

            check("Correct Number of Centroids",
                    result.getCentroids().size() == 4);

            check("Correct Number of Assignments",
                    result.getAssignments().length == size);

            check("Correct Assignments",
                    verifyAssignments(data, result));

            check("Correct SSE Calculation",
                    verifySSE(data, result));

            check("Finite Non-negative SSE",
                    Double.isFinite(result.getSSE()) &&
                    result.getSSE() >= 0);

            check("Valid Iteration Count",
                    result.getIterations() >= 1 &&
                    result.getIterations() <=
                            config.getMaxIterations());
        }
    }


    private static void testEdgeCases() {

        System.out.println("\n===== Edge Cases Test =====");

        List<Point> data = List.of(
                new Point(1, 1),
                new Point(3, 3),
                new Point(5, 5)
        );

        KMeans algorithm = new KMeansSequential();

        

        KMeansResult result1 = algorithm.fit(data,new KMeansConfig(1, 100, 0.001, 42));

        check("K = 1 Correct Centroid",result1.getCentroids().get(0).equals(new Point(3, 3)));

        check("K = 1 Correct SSE",approximatelyEqual(result1.getSSE(), 16.0));

        check("K = 1 Correct Assignments",Arrays.equals(result1.getAssignments(),new int[]{0, 0, 0}));

        

        KMeansResult result2 = algorithm.fit(data,new KMeansConfig(3, 100, 0.001, 42));

        check("K = Unique Points SSE = 0",result2.getSSE() == 0.0);

        check("K = Unique Points Correct Assignments",verifyAssignments(data, result2));

        KMeansResult result3 = algorithm.fit(
                data,
                new KMeansConfig(2, 1, 0.001, 42));

        check("Maximum Iterations Respected",
                result3.getIterations() == 1);

        check("Final Assignments After Iteration Limit",
                verifyAssignments(data, result3));

        check("Final SSE After Iteration Limit",
                verifySSE(data, result3));

        

        List<Point> duplicateData = List.of(
                new Point(1, 1),
                new Point(1, 1),
                new Point(5, 5),
                new Point(5, 5)
        );

        KMeansResult result4 = algorithm.fit(
                duplicateData,
                new KMeansConfig(2, 100, 0.001, 42));

        check("Duplicate Points Preserved",
                result4.getAssignments().length == 4);

        check("Duplicate Points SSE = 0",
                result4.getSSE() == 0.0);

        check("Duplicate Points Correct Assignments",
                verifyAssignments(duplicateData, result4));

        

        List<Point> weightedData = List.of(
                new Point(0, 0),
                new Point(0, 0),
                new Point(6, 0)
        );

        KMeansResult weightedResult = algorithm.fit(
                weightedData,
                new KMeansConfig(1, 100, 0.001, 42));

        check("Duplicates Included in Mean Calculation",
                weightedResult.getCentroids().get(0)
                        .equals(new Point(2, 0)));     

        List<Point> singleData = List.of(new Point(7, 8));

        KMeansResult result5 = algorithm.fit(
                singleData,
                new KMeansConfig(1, 100, 0.001, 42));

        check("Single Point Centroid",
                result5.getCentroids().get(0)
                        .equals(new Point(7, 8)));

        check("Single Point SSE = 0",
                result5.getSSE() == 0.0);

        check("Single Point Assignment",
                Arrays.equals(
                        result5.getAssignments(), new int[]{0}));

    

        List<Point> negativeData = List.of(
                new Point(-1, -1),
                new Point(-3, -3),
                new Point(-5, -5)
        );

        KMeansResult result6 = algorithm.fit(
                negativeData,
                new KMeansConfig(1, 100, 0.001, 42));

        check("Negative Coordinates Centroid",
                result6.getCentroids().get(0)
                        .equals(new Point(-3, -3)));

        check("Negative Coordinates SSE",approximatelyEqual(result6.getSSE(), 16.0));

        KMeansResult result7 = algorithm.fit(
                data,
                new KMeansConfig(1, 100, 0.0, 42));

        check("Zero Tolerance Correct Result",
                result7.getCentroids().get(0)
                        .equals(new Point(3, 3)));

        KMeansResult result8 = algorithm.fit(
                data,
                new KMeansConfig(1, 100, 1000.0, 42));

        check("Tolerance Stopping Condition",
                result8.getIterations() == 1);

        expectException("Algorithm Rejects Invalid K",
                () -> algorithm.fit(
                        data,
                        new KMeansConfig(4, 100, 0.001, 42)));

        expectException("Algorithm Rejects Empty Dataset",
                () -> algorithm.fit(
                        List.of(),
                        new KMeansConfig(1, 100, 0.001, 42)));

        expectException("Algorithm Rejects Null Configuration",
                () -> algorithm.fit(data, null));
    }


    private static void testEmptyClusterReseeding() {

        System.out.println(
                "\n===== Empty Cluster Reseeding Test =====");

        List<Point> data = List.of(
                new Point(0, 0),
                new Point(2, 0),
                new Point(5, 0),
                new Point(10, 0),
                new Point(20, 0)
        );

        List<Point> activeCentroids = new ArrayList<>(List.of(
                new Point(0, 0),
                new Point(10, 0)
        ));

        Point replacement =
                KMeansUtils.findFarthestPoint(
                        data, activeCentroids);

        check("First Replacement Centroid",
                new Point(20, 0).equals(replacement));

        if (replacement == null) {
            return;
        }

        activeCentroids.add(replacement);

        Point secondReplacement =
                KMeansUtils.findFarthestPoint(
                        data, activeCentroids);

        check("Second Replacement Centroid",
                new Point(5, 0).equals(secondReplacement));

        check("Different Replacement Centroids",
                secondReplacement != null &&
                !replacement.equals(secondReplacement));

        check("Replacement Belongs to Dataset",
                data.contains(replacement) &&
                secondReplacement != null &&
                data.contains(secondReplacement));
    }


    private static boolean verifyAssignments(
            List<Point> data, KMeansResult result) {

        List<Point> centroids = result.getCentroids();
        int[] assignments = result.getAssignments();

        if (assignments.length != data.size() ||
                centroids.isEmpty()) {

            return false;
        }

        for (int i = 0; i < data.size(); i++) {

            Point point = data.get(i);

            int assignedCluster = assignments[i];

            if (assignedCluster < 0 ||
                    assignedCluster >= centroids.size()) {

                return false;
            }

            double assignedDistance =
                    point.distanceSquared(
                            centroids.get(assignedCluster));

            if (!Double.isFinite(assignedDistance)) {
                return false;
            }

            for (Point centroid : centroids) {

                double distance =
                        point.distanceSquared(centroid);

                if (distance < assignedDistance) {
                    return false;
                }
            }
        }

        return true;
    }


    private static boolean verifySSE(
            List<Point> data, KMeansResult result) {

        List<Point> centroids = result.getCentroids();
        int[] assignments = result.getAssignments();

        if (assignments.length != data.size()) {
            return false;
        }

        double expectedSSE = 0.0;

        for (int i = 0; i < data.size(); i++) {

            int clusterIndex = assignments[i];

            if (clusterIndex < 0 ||
                    clusterIndex >= centroids.size()) {

                return false;
            }

            Point point = data.get(i);
            Point centroid = centroids.get(clusterIndex);

            double dx = point.getX() - centroid.getX();
            double dy = point.getY() - centroid.getY();

            expectedSSE += dx * dx + dy * dy;
        }

        return Double.isFinite(expectedSSE) &&
                Double.isFinite(result.getSSE()) &&
                approximatelyEqual(expectedSSE, result.getSSE());
    }
    

    private static boolean verifyCentroidMeans(
            List<Point> data, KMeansResult result) {

        List<Point> centroids = result.getCentroids();
        int[] assignments = result.getAssignments();

        if (assignments.length != data.size()) {
            return false;
        }

        int k = centroids.size();

        double[] sumX = new double[k];
        double[] sumY = new double[k];
        int[] counts = new int[k];

        for (int i = 0; i < data.size(); i++) {

            int clusterIndex = assignments[i];

            if (clusterIndex < 0 || clusterIndex >= k) {
                return false;
            }

            sumX[clusterIndex] += data.get(i).getX();
            sumY[clusterIndex] += data.get(i).getY();

            counts[clusterIndex]++;
        }

        for (int i = 0; i < k; i++) {

            if (counts[i] == 0) {
                return false;
            }

            double meanX = sumX[i] / counts[i];
            double meanY = sumY[i] / counts[i];

            Point centroid = centroids.get(i);

            if (!approximatelyEqual(meanX, centroid.getX()) ||
                    !approximatelyEqual(meanY, centroid.getY())) {

                return false;
            }
        }

        return true;
    }


    private static void printResult(KMeansResult result) {

        System.out.println("Final Centroids:");

        for (Point centroid : result.getCentroids()) {

            System.out.println(
                    "(" + centroid.getX() +
                    ", " + centroid.getY() + ")");
        }

        int[] assignments = result.getAssignments();

        if (assignments.length <= 20) {

            System.out.println(
                    "Assignments: " +
                    Arrays.toString(assignments));
        }

        System.out.println(
                "Number of Assignments: " + assignments.length);

        System.out.println(
                "Iterations: " + result.getIterations());

        System.out.println("SSE: " + result.getSSE());

        System.out.println(
                "Execution Time (ms): " +
                result.getExecutionTimeNanos() / 1_000_000.0);
    }


    private static void testIterationTiming() {

        System.out.println("\n===== Iteration Timing Test =====");
        List<Point> data = DataGenerator.generate(1000, 4, 2.0, 42);
        KMeans algorithm = new KMeansSequential();
        KMeansResult result = algorithm.fit(data,new KMeansConfig(4, 100, 0.001, 42));
        List<Long> times = result.getIterationTimesNanos();

        check("Timing Count Matches Iterations",times.size() == result.getIterations());

        boolean validTimes = true;

        long totalIterationTime = 0;

        for (long time : times) {

            if (time < 0) {
                validTimes = false;
            }

            totalIterationTime += time;
        }

        check("Valid Iteration Times", validTimes);

        check("Iteration Times Within Overall Time",totalIterationTime <=result.getExecutionTimeNanos());

        System.out.println("Iterations: " + result.getIterations());

        System.out.println("Iteration Times (ns): " + times);

        System.out.println("Overall Time (ns): " + result.getExecutionTimeNanos());
    }

}
