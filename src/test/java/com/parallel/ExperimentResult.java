package com.parallel;

public class ExperimentResult {
    
    private int datasetSize;
    private int k;
    private int threshold;

    private double sequentialTime;
    private double parallelTime;

    private double sequentialSSE;
    private double parallelSSE;

    private int sequentialIterations;
    private int parallelIterations;

    private double speedup;

    public ExperimentResult(
            int datasetSize,
            int k,
            int threshold,
            double sequentialTime,
            double parallelTime,
            double sequentialSSE,
            double parallelSSE,
            int sequentialIterations,
            int parallelIterations) {

        this.datasetSize = datasetSize;
        this.k = k;
        this.threshold = threshold;
        this.sequentialTime = sequentialTime;
        this.parallelTime = parallelTime;
        this.sequentialSSE = sequentialSSE;
        this.parallelSSE = parallelSSE;
        this.sequentialIterations = sequentialIterations;
        this.parallelIterations = parallelIterations;
        this.speedup = parallelTime > 0 ? sequentialTime / parallelTime : 0;
    }

    public int getDatasetSize() {
        return datasetSize;
    }

    public int getK() {
        return k;
    }

    public int getThreshold() {
        return threshold;
    }

    public double getSequentialTime() {
        return sequentialTime;
    }

    public double getParallelTime() {
        return parallelTime;
    }

    public double getSequentialSSE() {
        return sequentialSSE;
    }

    public double getParallelSSE() {
        return parallelSSE;
    }

    public int getSequentialIterations() {
        return sequentialIterations;
    }

    public int getParallelIterations() {
        return parallelIterations;
    }

    public double getSpeedup() {
        return speedup;
    }

}
