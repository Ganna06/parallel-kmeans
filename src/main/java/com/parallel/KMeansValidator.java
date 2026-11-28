package com.parallel;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class KMeansValidator {

    public static void validate(
            List<Point> data,
            KMeansConfig config) {

        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException(
                "Dataset must not be null or empty.");
        }

        if (config == null) {
            throw new IllegalArgumentException(
                "Configuration must not be null.");
        }

        for (Point point : data) {
            if (point == null) {
                throw new IllegalArgumentException(
                    "Dataset must not contain null points.");
            }
        }

        Set<Point> uniquePoints = new HashSet<>(data);

        if (config.getK() > uniquePoints.size()) {
            throw new IllegalArgumentException(
                "K must not exceed the number of unique points.");
        }
    }
}