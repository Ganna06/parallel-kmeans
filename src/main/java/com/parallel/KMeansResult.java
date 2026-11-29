package com.parallel;

import java.util.List;

public class KMeansResult {

    private final List<Point> centroids;
    private final int[] assignments;
    private final int iterations;
    private final double sse;
    private final long executionTimeNanos;
    private final List<Long> iterationTimesNanos;

    public KMeansResult(
            List<Point> centroids,
            int[] assignments,
            int iterations,
            double sse,
            long executionTimeNanos) {

        this(centroids, assignments, iterations,
                sse, executionTimeNanos, List.of());
    }

    public KMeansResult(
            List<Point> centroids,
            int[] assignments,
            int iterations,
            double sse,
            long executionTimeNanos,
            List<Long> iterationTimesNanos) {

        this.centroids = List.copyOf(centroids);
        this.assignments = assignments.clone();
        this.iterations = iterations;
        this.sse = sse;
        this.executionTimeNanos = executionTimeNanos;
        this.iterationTimesNanos =
                List.copyOf(iterationTimesNanos);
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

    public List<Long> getIterationTimesNanos() {
        return iterationTimesNanos;
    }
}