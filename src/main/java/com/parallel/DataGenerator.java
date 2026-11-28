
package com.parallel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class DataGenerator {

    public static List<Point> generate(
            int numberOfPoints,
            int numberOfBlobs,
            double spread,
            long seed ) {

        
        if (numberOfPoints <= 0) {
            throw new IllegalArgumentException(
                "Number of points must be positive.");
        }

        if (numberOfBlobs <= 0 ||
            numberOfBlobs > numberOfPoints) {
            throw new IllegalArgumentException(
                "Invalid number of blobs.");
        }

        if (!Double.isFinite(spread) || spread <= 0) {
            throw new IllegalArgumentException(
                "Spread must be finite and positive.");
        }

        List<Point> data = new ArrayList<>(numberOfPoints);

        Random random = new Random(seed);

        int pointsPerBlob = numberOfPoints / numberOfBlobs;
        int remainingPoints = numberOfPoints % numberOfBlobs;

        
        for (int i = 0; i < numberOfBlobs; i++) {

            double centerX = random.nextDouble() * 100;
            double centerY = random.nextDouble() * 100;

            int currentBlobSize = pointsPerBlob;

            if (i < remainingPoints) {
                currentBlobSize++;
            }

            for (int j = 0; j < currentBlobSize; j++) {

                double x = centerX +
                           random.nextGaussian() * spread;

                double y = centerY +
                           random.nextGaussian() * spread;

                data.add(new Point(x, y));
            }
        }

        
        Collections.shuffle(data, random);

        return data;
    }
}
