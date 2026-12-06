package com.parallel;

import java.util.ArrayList;
import java.util.List;

public class KMeansSequential implements KMeans {

    @Override
    public KMeansResult fit(List<Point> data, KMeansConfig config) {
        return fit(data, config, false);
    }

    public KMeansResult fit(List<Point> data, KMeansConfig config, boolean recordHistory) {

        KMeansValidator.validate(data, config);

        long startTime = System.nanoTime();

        List<Point> initialCentroids = KMeansInitializer.initialize(data, config);

        List<Cluster> clusters = new ArrayList<>();

        for (Point centroid : initialCentroids) {
            clusters.add(new Cluster(centroid));
        }

        int[] assignments = new int[data.size()];

        int iterations = 0;

        List<Long> iterationTimesNanos = new ArrayList<>();
        List<IterationSnapshot> iterationHistory = new ArrayList<>();

        while (iterations < config.getMaxIterations()) {

            long iterationStartTime = System.nanoTime();

            for (Cluster cluster : clusters) {
                cluster.clearPoints();
            }

            assignPoints(data, clusters, assignments);

            if (recordHistory) {
                iterationHistory.add(createSnapshot(iterations + 1, clusters, assignments));
            }

            double maxMovement = updateCentroids(data, clusters);

            iterations++;

            iterationTimesNanos.add(System.nanoTime() - iterationStartTime);

            if (maxMovement <= config.getTolerance()) {
                break;
            }
        }

        for (Cluster cluster : clusters) {
            cluster.clearPoints();
        }

        assignPoints(data, clusters, assignments);

        List<Point> finalCentroids = new ArrayList<>();

        for (Cluster cluster : clusters) {
            finalCentroids.add(cluster.getCentroid());
        }

        if (recordHistory) {
            iterationHistory.add(
                    new IterationSnapshot(
                            iterations + 1,
                            finalCentroids,
                            assignments));
        }

        double sse = calculateSSE(data, finalCentroids, assignments);

        long executionTimeNanos = System.nanoTime() - startTime;

        return new KMeansResult(
                finalCentroids,
                assignments,
                iterations,
                sse,
                executionTimeNanos,
                iterationTimesNanos,
                iterationHistory);
    }

    private IterationSnapshot createSnapshot(
            int iterationNumber,
            List<Cluster> clusters,
            int[] assignments) {

        List<Point> centroids = new ArrayList<>();

        for (Cluster cluster : clusters) {
            centroids.add(cluster.getCentroid());
        }

        return new IterationSnapshot(
                iterationNumber,
                centroids,
                assignments);
    }

    private void assignPoints(List<Point> data, List<Cluster> clusters, int[] assignments) {

        for (int i = 0; i < data.size(); i++) {
            Point point = data.get(i);
            double minDistance = Double.POSITIVE_INFINITY;
            int nearestCluster = 0;

            for (int j = 0; j < clusters.size(); j++) {

                Point centroid = clusters.get(j).getCentroid();
                double distance = point.distanceSquared(centroid);

                if (distance < minDistance) {

                    minDistance = distance;
                    nearestCluster = j;

                }
            }
            assignments[i] = nearestCluster;
            clusters.get(nearestCluster).addPoint(point);
        }
    }

    private double updateCentroids(List<Point> data, List<Cluster> clusters) {

        double maxMovement = 0.0;
        List<Point> activeCentroids = new ArrayList<>();
        List<Cluster> emptyClusters = new ArrayList<>();

        for (Cluster cluster : clusters) {

            if (cluster.size() == 0) {
                emptyClusters.add(cluster);
                continue;
            }

            Point oldCentroid = cluster.getCentroid();
            Point newCentroid = cluster.calculateMean();
            cluster.setCentroid(newCentroid);

            activeCentroids.add(newCentroid);
            double movement = Math.sqrt(oldCentroid.distanceSquared(newCentroid));

            if (movement > maxMovement) {
                maxMovement = movement;
            }
        }

        for (Cluster cluster : emptyClusters) {

            Point newCentroid = KMeansUtils.findFarthestPoint(data, activeCentroids);
            cluster.setCentroid(newCentroid);
            activeCentroids.add(newCentroid);

            maxMovement = Double.POSITIVE_INFINITY;
        }

        return maxMovement;
    }

    private double calculateSSE(List<Point> data, List<Point> centroids, int[] assignments) {

        double sse = 0.0;

        for (int i = 0; i < data.size(); i++) {
            Point point = data.get(i);
            int clusterIndex = assignments[i];
            Point centroid = centroids.get(clusterIndex);
            sse += point.distanceSquared(centroid);
        }

        return sse;
    }

}
