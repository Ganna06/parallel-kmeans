package com.parallel;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;

public class ManualTests {

    public static void main(String[] args) {

        testPoint();
        testCluster();
        testConfig();
        testResult();
        testValidator();
        testDataGenerator();

    }

    private static void testPoint() {

        System.out.println("\n===== Point Test =====");

        Point p1 = new Point(3, 2);
        Point p2 = new Point(6, 6);

        System.out.println("X: " + p1.getX());
        System.out.println("Y: " + p1.getY());

        System.out.println("Distance squared: "
                + p1.distanceSquared(p2));

        System.out.println("Same point distance: "
                + p1.distanceSquared(p1));

        try {
            new Point(Double.NaN, 3);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        Point a = new Point(2, 3);
        Point b = new Point(2, 3);
        Point c = new Point(5, 6);

        System.out.println("Equal points: " + a.equals(b));

        System.out.println("Equal hash codes: "
                + (a.hashCode() == b.hashCode()));

        System.out.println("Different points: "
                + !a.equals(c));

        Point z1 = new Point(0.0, 3);
        Point z2 = new Point(-0.0, 3);

        System.out.println("Zero equality: "
                + z1.equals(z2));

        System.out.println("Zero hash equality: "
                + (z1.hashCode() == z2.hashCode()));

        List<Point> points = List.of(
            a, b, c, new Point(5, 6), new Point(7, 8)
        );

        System.out.println("Unique points: "
                + new HashSet<>(points).size());
    }


    private static void testCluster() {

        System.out.println("\n===== Cluster Test =====");

        Cluster cluster = new Cluster(new Point(2, 3));

        System.out.println("Initial size: " + cluster.size());

        cluster.addPoint(new Point(1, 2));
        cluster.addPoint(new Point(3, 4));
        cluster.addPoint(new Point(5, 6));

        System.out.println("Size after adding: "
                + cluster.size());

        System.out.println("Old centroid: ("
                + cluster.getCentroid().getX() + ", "
                + cluster.getCentroid().getY() + ")");

        Point mean = cluster.calculateMean();

        System.out.println("Calculated mean: ("
                + mean.getX() + ", " + mean.getY() + ")");

        cluster.setCentroid(mean);

        System.out.println("Updated centroid: ("
                + cluster.getCentroid().getX() + ", "
                + cluster.getCentroid().getY() + ")");

        cluster.clearPoints();

        System.out.println("Size after clearing: "
                + cluster.size());
    }


    private static void testConfig() {

        System.out.println("\n===== Config Test =====");

        KMeansConfig config =
                new KMeansConfig(3, 100, 0.001, 42);

        System.out.println("K: " + config.getK());

        System.out.println("Max iterations: "
                + config.getMaxIterations());

        System.out.println("Tolerance: "
                + config.getTolerance());

        System.out.println("Seed: " + config.getSeed());

        try {
            new KMeansConfig(0, 100, 0.001, 42);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }


    private static void testResult() {

        System.out.println("\n===== Result Test =====");

        KMeansResult result = new KMeansResult(
            List.of(
                new Point(2, 3),
                new Point(10, 11)
            ),
            new int[]{0, 0, 1, 1, 0},
            12,
            16.0,
            5000000L
        );

        System.out.println("Number of centroids: "
                + result.getCentroids().size());

        System.out.println("Assignments: "
                + Arrays.toString(result.getAssignments()));

        System.out.println("Iterations: "
                + result.getIterations());

        System.out.println("SSE: " + result.getSSE());

        System.out.println("Execution time (ns): "
                + result.getExecutionTimeNanos());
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

        KMeansValidator.validate(data, config);

        System.out.println(
                "Valid dataset and configuration.");

        try {
            KMeansValidator.validate(
                data,
                new KMeansConfig(4, 100, 0.001, 42)
            );
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }

        System.out.println("Original dataset size: "
                + data.size());
    }


    private static void testDataGenerator() {

        System.out.println("\n===== Data Generator Test =====");

        List<Point> data =
                DataGenerator.generate(1000, 3, 2.0, 42);

        System.out.println("Number of generated points: "
                + data.size());

        System.out.println("First 5 points:");

        for (int i = 0; i < 5; i++) {

            Point point = data.get(i);

            System.out.printf(
                "Point %d: (%.4f, %.4f)%n",
                i + 1, point.getX(), point.getY()
            );
        }

        System.out.println("\nReproducibility Test:");

        List<Point> data2 =
                DataGenerator.generate(1000, 3, 2.0, 42);

        System.out.println("Same dataset: "
                + data.equals(data2));

        System.out.println("\nUneven Distribution Test:");

        List<Point> unevenData =
                DataGenerator.generate(10, 3, 2.0, 42);

        System.out.println("Number of generated points: "
                + unevenData.size());

        System.out.println("\nInvalid Input Test:");

        try {
            DataGenerator.generate(3, 5, 2.0, 42);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }
}