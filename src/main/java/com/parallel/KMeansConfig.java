package com.parallel;


public class KMeansConfig {

    private final int k;
    private final int maxIterations;
    private final double tolerance;
    private final long seed;


    public KMeansConfig(int k,int maxIterations,double tolerance, long seed){

        if (k <= 0) {
            throw new IllegalArgumentException("K must be positive.");  
        }

        if (maxIterations <= 0) {
            throw new IllegalArgumentException("Max iterations must be positive.");
        }

        if (!Double.isFinite(tolerance) || tolerance < 0) {
            throw new IllegalArgumentException("Tolerance must be finite and non-negative.");
        }

        this.k = k;
        this.maxIterations = maxIterations;
        this.tolerance = tolerance;
        this.seed = seed;
    }


    public int getK(){
        return k;
    }


    public int getMaxIterations() {
        return maxIterations;
    }


    public double getTolerance() {
        return tolerance;
    }


    public long getSeed() {
        return seed;
    }
}
