package com.parallel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;


public class KMeansInitializer {
    
    public static List<Point> initialize(List<Point> data, KMeansConfig config){

        Set<Point> uniquePoints = new LinkedHashSet<>(data);
        List<Point> candidates = new ArrayList<>(uniquePoints);
        Random random = new Random(config.getSeed());
        Collections.shuffle(candidates,random);
        return new ArrayList<>(
            candidates.subList(0, config.getK())
        );

    }
   
}

