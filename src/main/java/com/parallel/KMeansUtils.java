package com.parallel;

import java.util.List;

public class KMeansUtils {

    public static Point findFarthestPoint(
            List<Point> data,
            List<Point> activeCentroids) {

        Point farthestPoint = null;
        double maxDistance = -1.0;

        for (Point point : data) {

            if (activeCentroids.contains(point)) {
                continue;
            }

            double minDistance = Double.POSITIVE_INFINITY;

            for (Point centroid : activeCentroids) {

                double distance =
                        point.distanceSquared(centroid);

                if (distance < minDistance) {
                    minDistance = distance;
                }
            }

            if (minDistance > maxDistance) {

                maxDistance = minDistance;
                farthestPoint = point;

            }
        }

        return farthestPoint;
    }
}