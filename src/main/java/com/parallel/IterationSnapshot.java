package com.parallel;

import java.util.List;

public class IterationSnapshot {

    private final int iterationNumber;
    private final List<Point> centroids;
    private final int[] assignments;

    public IterationSnapshot(
            int iterationNumber,
            List<Point> centroids,
            int[] assignments) {

        this.iterationNumber = iterationNumber;
        this.centroids = List.copyOf(centroids);
        this.assignments = assignments.clone();
    }

    public int getIterationNumber() {
        return iterationNumber;
    }

    public List<Point> getCentroids() {
        return centroids;
    }

    public int[] getAssignments() {
        return assignments.clone();
    }
}