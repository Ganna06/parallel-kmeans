package com.parallel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;

/**
 * Parallel implementation of K-Means using the Fork/Join framework.
 *
 * Point assignments are performed in parallel, while each task
 * maintains its own local accumulators.
 */
public class KMeansParallel implements KMeans {

    private static final int DEFAULT_THRESHOLD = 1000;

    private final int threshold;

    /**
     * Creates a parallel K-Means implementation with the default threshold.
     */
    public KMeansParallel() {
        this(DEFAULT_THRESHOLD);
    }

    /**
     * Creates a parallel K-Means implementation with a custom threshold.
     */
    public KMeansParallel(int threshold) {

        if (threshold <= 0) {
            throw new IllegalArgumentException(
                    "Threshold must be positive.");
        }

        this.threshold = threshold;
    }

    @Override
    public KMeansResult fit(List<Point> data, KMeansConfig config) {

        // Validate the input before starting.
        KMeansValidator.validate(data, config);

        long startTime = System.nanoTime();

        // Initialize the centroids using the existing initializer.
        List<Point> centroids = KMeansInitializer.initialize(data, config);

        int k = config.getK();
        int n = data.size();

        int[] assignments = new int[n];

        int iterations = 0;

        List<Long> iterationTimesNanos = new ArrayList<>();

        // Create a dedicated Fork/Join pool for this execution.
        ForkJoinPool pool = new ForkJoinPool();

        try {

            for (int iteration = 0; iteration < config.getMaxIterations(); iteration++) {

                long iterationStart = System.nanoTime();

                // Perform point assignments in parallel.
                PartialResult partialResult = pool.invoke(
                        new KMeansAssignTask(
                                data,
                                centroids,
                                0,
                                n,
                                threshold));

                assignments = partialResult.getAssignments();

                double[] sumX = partialResult.getSumX();
                double[] sumY = partialResult.getSumY();
                int[] counts = partialResult.getCounts();

                List<Point> updatedCentroids = new ArrayList<>(k);

                // Calculate the new centroid for every non-empty cluster.
                for (int clusterIndex = 0; clusterIndex < k; clusterIndex++) {

                    if (counts[clusterIndex] > 0) {

                        double meanX = sumX[clusterIndex] / counts[clusterIndex];

                        double meanY = sumY[clusterIndex] / counts[clusterIndex];

                        updatedCentroids.add(
                                new Point(meanX, meanY));

                    } else {

                        // Temporarily retain the old centroid.
                        updatedCentroids.add(
                                centroids.get(clusterIndex));
                    }
                }

                // Keep track of non-empty updated centroids.
                List<Point> activeCentroids = new ArrayList<>();

                for (int clusterIndex = 0; clusterIndex < k; clusterIndex++) {

                    if (counts[clusterIndex] > 0) {
                        activeCentroids.add(
                                updatedCentroids.get(clusterIndex));
                    }
                }

                // Reseed empty clusters using the existing utility.

                boolean reseeded = false;

                for (int clusterIndex = 0; clusterIndex < k; clusterIndex++) {

                    if (counts[clusterIndex] == 0) {

                        Point farthestPoint = KMeansUtils.findFarthestPoint(
                                data,
                                activeCentroids);

                        if (farthestPoint == null) {
                            throw new IllegalStateException(
                                    "Unable to reseed an empty cluster.");
                        }

                        updatedCentroids.set(
                                clusterIndex,
                                farthestPoint);

                        activeCentroids.add(farthestPoint);
                        reseeded = true;
                    }
                }

                // Calculate the maximum movement between old and new centroids.
                double maxMovement = 0.0;

                for (int clusterIndex = 0; clusterIndex < k; clusterIndex++) {

                    double movement = Math.sqrt(
                            centroids.get(clusterIndex).distanceSquared(
                                    updatedCentroids.get(clusterIndex)));

                    maxMovement = Math.max(maxMovement, movement);
                }

                centroids = updatedCentroids;

                iterations++;

                long iterationEnd = System.nanoTime();

                iterationTimesNanos.add(
                        iterationEnd - iterationStart);

                // Stop if the centroids have converged.
                if (!reseeded && maxMovement <= config.getTolerance()) {
                    break;
                }
            }

            // Perform one final assignment using the final centroids.
            PartialResult finalResult = pool.invoke(
                    new KMeansAssignTask(
                            data,
                            centroids,
                            0,
                            n,
                            threshold));

            assignments = finalResult.getAssignments();

            // Calculate the final sum of squared errors.
            double sse = calculateSSE(
                    data,
                    centroids,
                    assignments);

            long executionTimeNanos = System.nanoTime() - startTime;

            return new KMeansResult(
                    centroids,
                    assignments,
                    iterations,
                    sse,
                    executionTimeNanos,
                    iterationTimesNanos);

        } finally {

            // Release the Fork/Join pool resources.
            pool.shutdown();
        }
    }

    /**
     * Calculates the Sum of Squared Errors (SSE)
     * using the final assignments and centroids.
     */
    private double calculateSSE(
            List<Point> data,
            List<Point> centroids,
            int[] assignments) {

        double sse = 0.0;

        for (int i = 0; i < data.size(); i++) {

            int clusterIndex = assignments[i];

            sse += data.get(i).distanceSquared(
                    centroids.get(clusterIndex));
        }

        return sse;
    }
}
