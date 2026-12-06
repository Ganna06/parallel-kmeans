package com.parallel;

import java.util.ArrayList;
import java.util.List;

public class KMeansResultHistoryTests {

    public static void main(String[] args) {

        List<Point> centroids = List.of(
                new Point(1, 2),
                new Point(8, 9)
        );

        int[] assignments = {0, 0, 1, 1};

        List<Long> iterationTimes =
                List.of(100L, 200L);

        

        KMeansResult result1 = new KMeansResult(
                centroids, assignments, 2, 5.0, 500L
        );

        check(
                result1.getIterationTimesNanos().isEmpty()
                && result1.getIterationHistory().isEmpty(),
                "First constructor"
        );

       

        KMeansResult result2 = new KMeansResult(
                centroids, assignments, 2, 5.0,
                500L, iterationTimes
        );

        check(
                result2.getIterationTimesNanos()
                        .equals(iterationTimes),
                "Second constructor timing"
        );

        check(
                result2.getIterationHistory().isEmpty(),
                "Second constructor empty history"
        );

        

        IterationSnapshot snapshot1 =
                new IterationSnapshot(
                        1, centroids, assignments
                );

        IterationSnapshot snapshot2 =
                new IterationSnapshot(
                        2, centroids, assignments
                );

        List<IterationSnapshot> history =
                new ArrayList<>();

        history.add(snapshot1);
        history.add(snapshot2);

       

        KMeansResult result3 = new KMeansResult(
                centroids, assignments, 2, 5.0,
                500L, iterationTimes, history
        );

        check(
                result3.getIterationHistory().equals(
                        List.of(snapshot1, snapshot2)),
                "Third constructor history"
        );

        

        history.clear();

        check(
                result3.getIterationHistory().size() == 2,
                "Original history protection"
        );

        

        boolean protectedHistory = false;

        try {
            result3.getIterationHistory().clear();
        } catch (UnsupportedOperationException e) {
            protectedHistory = true;
        }

        check(
                protectedHistory
                && result3.getIterationHistory().size() == 2,
                "Getter history protection"
        );

        System.out.println(
                "All 6 result history tests passed."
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