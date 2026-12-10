package com.parallel;

import java.util.Arrays;
import java.util.List;

public class HistoryVerificationTests {

    public static void main(String[] args) {

        List<Point> data =
                DataGenerator.generate(1000, 4, 10.0, 42L);

        KMeansConfig config =
                new KMeansConfig(4, 100, 0.000001, 42L);

        KMeansSequential sequential =
                new KMeansSequential();

        KMeansParallel parallel =
                new KMeansParallel(512);

        KMeansResult normalResult =
                parallel.fit(data, config);

        KMeansResult sequentialResult =
                sequential.fit(data, config, true);

        KMeansResult parallelResult =
                parallel.fit(data, config, true);

        check(
                normalResult.getIterationHistory().isEmpty(),
                "Parallel history disabled by default"
        );

        check(
                resultsMatch(normalResult, parallelResult),
                "Parallel result unchanged by recording"
        );

        check(
                resultsMatch(sequentialResult, parallelResult),
                "Sequential and parallel final results match"
        );

        List<IterationSnapshot> sequentialHistory =
                sequentialResult.getIterationHistory();

        List<IterationSnapshot> parallelHistory =
                parallelResult.getIterationHistory();

        check(
                parallelHistory.size()
                        == parallelResult.getIterations() + 1,
                "Correct parallel snapshot count"
        );

        check(
                sequentialHistory.size() == parallelHistory.size(),
                "Same history size"
        );

        for (int i = 0; i < sequentialHistory.size(); i++) {

            IterationSnapshot seqSnapshot =
                    sequentialHistory.get(i);

            IterationSnapshot parSnapshot =
                    parallelHistory.get(i);

            check(
                    seqSnapshot.getIterationNumber() == i + 1
                    && parSnapshot.getIterationNumber() == i + 1,
                    "Snapshot numbering " + (i + 1)
            );

            check(
                    centroidsMatch(
                            seqSnapshot.getCentroids(),
                            parSnapshot.getCentroids()),
                    "Snapshot centroids match " + (i + 1)
            );

            check(
                    Arrays.equals(
                            seqSnapshot.getAssignments(),
                            parSnapshot.getAssignments()),
                    "Snapshot assignments match " + (i + 1)
            );

            check(
                    validAssignments(data, seqSnapshot),
                    "Sequential nearest centroid " + (i + 1)
            );

            check(
                    validAssignments(data, parSnapshot),
                    "Parallel nearest centroid " + (i + 1)
            );
        }

        IterationSnapshot finalSnapshot =
                parallelHistory.get(parallelHistory.size() - 1);

        check(
                finalSnapshot.getCentroids()
                        .equals(parallelResult.getCentroids())
                && Arrays.equals(
                        finalSnapshot.getAssignments(),
                        parallelResult.getAssignments()),
                "Parallel final snapshot matches final result"
        );

        System.out.println(
                "All history verification tests passed."
        );
    }

    private static boolean resultsMatch(
            KMeansResult first, KMeansResult second) {

        return first.getIterations() == second.getIterations()
                && approximatelyEqual(
                        first.getSSE(), second.getSSE())
                && Arrays.equals(
                        first.getAssignments(),
                        second.getAssignments())
                && centroidsMatch(
                        first.getCentroids(),
                        second.getCentroids());
    }

    private static boolean centroidsMatch(
            List<Point> first, List<Point> second) {

        if (first.size() != second.size()) {
            return false;
        }

        for (int i = 0; i < first.size(); i++) {

            if (!approximatelyEqual(
                    first.get(i).getX(),
                    second.get(i).getX())
                || !approximatelyEqual(
                    first.get(i).getY(),
                    second.get(i).getY())) {

                return false;
            }
        }

        return true;
    }

    private static boolean validAssignments(
            List<Point> data,
            IterationSnapshot snapshot) {

        List<Point> centroids = snapshot.getCentroids();

        int[] assignments = snapshot.getAssignments();

        if (assignments.length != data.size()
                || centroids.isEmpty()) {
            return false;
        }

        for (int i = 0; i < data.size(); i++) {

            int assignedCluster = assignments[i];

            if (assignedCluster < 0
                    || assignedCluster >= centroids.size()) {
                return false;
            }

            Point point = data.get(i);

            double assignedDistance = point.distanceSquared(
                    centroids.get(assignedCluster));

            for (Point centroid : centroids) {

                double distance =
                        point.distanceSquared(centroid);

                if (distance < assignedDistance
                        && !approximatelyEqual(
                                distance, assignedDistance)) {

                    return false;
                }
            }
        }

        return true;
    }

    private static boolean approximatelyEqual(
            double a, double b) {

        if (!Double.isFinite(a) || !Double.isFinite(b)) {
            return false;
        }

        return Math.abs(a - b)
                <= 1e-9 * Math.max(
                        1.0,
                        Math.max(Math.abs(a), Math.abs(b)));
    }

    private static void check(
            boolean condition, String testName) {

        if (!condition) {
            throw new AssertionError(
                    "FAILED: " + testName);
        }

        System.out.println("PASSED: " + testName);
    }
}