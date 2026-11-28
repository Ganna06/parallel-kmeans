package com.parallel;

import java.util.List;

public class KMeansResult {

    private final List<Point> centroids;
    private final int[] assignments;
    private final int iterations;
    private final double sse;
    private final long executionTimeNanos;

    public KMeansResult(List<Point> centroids,
                        int[] assignments,
                        int iterations,
                        double sse,
                        long executionTimeNanos) {

        this.centroids = List.copyOf(centroids);
        this.assignments = assignments.clone();
        this.iterations = iterations;
        this.sse = sse;
        this.executionTimeNanos = executionTimeNanos;
    }

    public List<Point> getCentroids() {
        return centroids;
    }

    public int[] getAssignments() {
        return assignments.clone();
    }

    public int getIterations() {
        return iterations;
    }

    public double getSSE() {
        return sse;
    }

    public long getExecutionTimeNanos() {
        return executionTimeNanos;
    }
}