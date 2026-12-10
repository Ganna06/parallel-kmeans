package com.parallel;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ForkJoinPool;

public class KMeansParallel implements KMeans {

    private static final int DEFAULT_THRESHOLD = 1000;

    private final int threshold;

    public KMeansParallel() {
        this(DEFAULT_THRESHOLD);
    }

    public KMeansParallel(int threshold) {

        if (threshold <= 0) {
            throw new IllegalArgumentException(
                    "Threshold must be positive.");
        }

        this.threshold = threshold;
    }

    @Override
    public KMeansResult fit(List<Point> data, KMeansConfig config) {

        return fit(data, config, false);
    }

    public KMeansResult fit(
            List<Point> data,
            KMeansConfig config,
            boolean recordHistory) {

        KMeansValidator.validate(data, config);

        long startTime = System.nanoTime();

        List<Point> centroids = KMeansInitializer.initialize(data, config);

        int k = config.getK();
        int n = data.size();

        int[] assignments = new int[n];

        int iterations = 0;

        List<Long> iterationTimesNanos = new ArrayList<>();

        List<IterationSnapshot> iterationHistory = new ArrayList<>();

        ForkJoinPool pool = new ForkJoinPool();

        try {

            for (int iteration = 0; iteration < config.getMaxIterations(); iteration++) {

                long iterationStart = System.nanoTime();

                PartialResult partialResult = pool.invoke(
                        new KMeansAssignTask(
                                data,
                                centroids,
                                0,
                                n,
                                threshold));

                assignments = partialResult.getAssignments();

                if (recordHistory) {

                    iterationHistory.add(
                            new IterationSnapshot(
                                    iterations + 1,
                                    centroids,
                                    assignments));
                }

                double[] sumX = partialResult.getSumX();
                double[] sumY = partialResult.getSumY();
                int[] counts = partialResult.getCounts();

                List<Point> updatedCentroids = new ArrayList<>(k);

                for (int clusterIndex = 0; clusterIndex < k; clusterIndex++) {

                    if (counts[clusterIndex] > 0) {

                        double meanX = sumX[clusterIndex] / counts[clusterIndex];

                        double meanY = sumY[clusterIndex] / counts[clusterIndex];

                        updatedCentroids.add(
                                new Point(meanX, meanY));

                    } else {

                        updatedCentroids.add(
                                centroids.get(clusterIndex));
                    }
                }

                List<Point> activeCentroids = new ArrayList<>();

                for (int clusterIndex = 0; clusterIndex < k; clusterIndex++) {

                    if (counts[clusterIndex] > 0) {
                        activeCentroids.add(
                                updatedCentroids.get(clusterIndex));
                    }
                }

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

                if (!reseeded && maxMovement <= config.getTolerance()) {
                    break;
                }
            }

            PartialResult finalResult = pool.invoke(
                    new KMeansAssignTask(
                            data,
                            centroids,
                            0,
                            n,
                            threshold));

            assignments = finalResult.getAssignments();

            if (recordHistory) {

                iterationHistory.add(
                        new IterationSnapshot(
                                iterations + 1,
                                centroids,
                                assignments));
            }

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
                    iterationTimesNanos,
                    iterationHistory);

        } finally {

            pool.shutdown();
        }
    }
    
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