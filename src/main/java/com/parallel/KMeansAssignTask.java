package com.parallel;

import java.util.List;
import java.util.concurrent.RecursiveTask;

/**
 * Assigns points to their nearest centroids using the Fork/Join framework.
 *
 * Large dataset ranges are divided into smaller tasks.
 * Each task calculates its own PartialResult, and the results
 * are merged after the subtasks finish.
 */
public class KMeansAssignTask extends RecursiveTask<PartialResult> {

    private final List<Point> data;
    private final List<Point> centroids;

    private final int start;
    private final int end;
    private final int threshold;

    public KMeansAssignTask(
            List<Point> data,
            List<Point> centroids,
            int start,
            int end,
            int threshold) {

        if (data == null || centroids == null) {
            throw new IllegalArgumentException(
                    "Data and centroids must not be null.");
        }

        if (centroids.isEmpty()) {
            throw new IllegalArgumentException(
                    "Centroids must not be empty.");
        }

        if (start < 0 || end > data.size() || start > end) {
            throw new IllegalArgumentException(
                    "Invalid dataset range.");
        }

        if (threshold <= 0) {
            throw new IllegalArgumentException(
                    "Threshold must be positive.");
        }

        this.data = data;
        this.centroids = centroids;
        this.start = start;
        this.end = end;
        this.threshold = threshold;
    }

    /**
     * Divides the dataset range recursively until each task
     * reaches the threshold.
     */
    @Override
    protected PartialResult compute() {

        int rangeSize = end - start;

        // Base case: process this range directly.
        if (rangeSize <= threshold) {
            return computeDirectly();
        }

        // Divide the current range into two smaller ranges.
        int middle = start + rangeSize / 2;

        KMeansAssignTask leftTask = new KMeansAssignTask(
                data, centroids, start, middle, threshold);

        KMeansAssignTask rightTask = new KMeansAssignTask(
                data, centroids, middle, end, threshold);

        // Execute the left task asynchronously.
        leftTask.fork();

        // Execute the right task in the current thread.
        PartialResult rightResult = rightTask.compute();

        // Wait for the left task to finish.
        PartialResult leftResult = leftTask.join();

        // Combine both partial results.
        return leftResult.merge(rightResult);
    }

    /**
     * Assigns every point in this task's range to its nearest centroid.
     * All accumulators are local to this task.
     */
    private PartialResult computeDirectly() {

        PartialResult result = new PartialResult(
                start,
                end,
                centroids.size());

        for (int i = start; i < end; i++) {

            Point point = data.get(i);

            int nearestCluster = 0;

            double minimumDistance = point.distanceSquared(centroids.get(0));

            // Find the nearest centroid.
            for (int j = 1; j < centroids.size(); j++) {

                double distance = point.distanceSquared(centroids.get(j));

                if (distance < minimumDistance) {
                    minimumDistance = distance;
                    nearestCluster = j;
                }
            }

            // Record the assignment and update local accumulators.
            result.recordAssignment(
                    i,
                    nearestCluster,
                    point);
        }

        return result;
    }
}
