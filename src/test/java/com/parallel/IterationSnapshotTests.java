package com.parallel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class IterationSnapshotTests {

    public static void main(String[] args) {

        List<Point> centroids = new ArrayList<>();

        centroids.add(new Point(1, 2));
        centroids.add(new Point(8, 9));

        int[] assignments = {0, 0, 1, 1};

        IterationSnapshot snapshot =new IterationSnapshot(1, centroids, assignments);

        
        check(
                snapshot.getIterationNumber() == 1,
                "Iteration number"
        );

        
        check(
                snapshot.getCentroids().equals(
                        List.of(
                                new Point(1, 2),
                                new Point(8, 9))),
                "Centroids"
        );

       
        check(
                Arrays.equals(
                        snapshot.getAssignments(),
                        new int[]{0, 0, 1, 1}),
                "Assignments"
        );

        
        assignments[0] = 1;

        check(
                snapshot.getAssignments()[0] == 0,
                "Original assignments protection"
        );

       
        centroids.set(0, new Point(100, 100));

        check(
                snapshot.getCentroids().get(0)
                        .equals(new Point(1, 2)),
                "Original centroids protection"
        );

        
        int[] returnedAssignments = snapshot.getAssignments();

        returnedAssignments[0] = 1;

        check(
                snapshot.getAssignments()[0] == 0,
                "Getter assignments protection"
        );

        System.out.println(
                "All 6 snapshot tests passed.");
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