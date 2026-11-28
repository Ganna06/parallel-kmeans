package com.parallel;

import java.util.List;

public interface KMeans {

    KMeansResult fit(List<Point> data,KMeansConfig config);
}