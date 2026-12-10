package com.parallel;

import java.util.Arrays;
import java.util.List;

public class SequentialHistoryTests {

    public static void main(String[] args) {

        List<Point> data =
                DataGenerator.generate(1000, 4, 10.0, 42L);

        KMeansConfig config =
                new KMeansConfig(4, 100, 0.000001, 42L);

        KMeansSequential sequential =
                new KMeansSequential();

        KMeansResult normalResult =
                sequential.fit(data, config);

        KMeansResult historyResult =
                sequential.fit(data, config, true);

        check(
                normalResult.getIterationHistory().isEmpty(),
                "History disabled by default"
        );

        List<IterationSnapshot> history =
                historyResult.getIterationHistory();

        check(
                history.size() == historyResult.getIterations() + 1,
                "Correct number of snapshots"
        );

        check(
                normalResult.getCentroids()
                        .equals(historyResult.getCentroids()),
                "Same final centroids"
        );

        check(
                Arrays.equals(
                        normalResult.getAssignments(),
                        historyResult.getAssignments()),
                "Same final assignments"
        );

        check(
                normalResult.getIterations()
                        == historyResult.getIterations(),
                "Same iteration count"
        );

        check(
                normalResult.getSSE() == historyResult.getSSE(),
                "Same SSE"
        );

        IterationSnapshot finalSnapshot =
                history.get(history.size() - 1);

        check(
                finalSnapshot.getCentroids()
                        .equals(historyResult.getCentroids()),
                "Final snapshot centroids"
        );

        check(
                Arrays.equals(
                        finalSnapshot.getAssignments(),
                        historyResult.getAssignments()),
                "Final snapshot assignments"
        );

        for (int i = 0; i < history.size(); i++) {

            IterationSnapshot snapshot = history.get(i);

            check(
                    snapshot.getIterationNumber() == i + 1
                    && snapshot.getCentroids().size() == config.getK()
                    && snapshot.getAssignments().length == data.size(),
                    "Snapshot structure " + (i + 1)
            );
        }

        System.out.println(
                "All sequential history tests passed."
        );
    }

    private static void check(
            boolean condition, String testName) {

        if (!condition) {
            throw new AssertionError(
                    "FAILED: " + testName
            );
        }

        System.out.println("PASSED: " + testName);
    }
}