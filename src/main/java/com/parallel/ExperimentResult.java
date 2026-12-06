package com.parallel;

import java.util.List;

public class ExperimentResult {

    private final int datasetSize;
    private final int k;
    private final int threshold;

    private final double sequentialTime;
    private final double parallelTime;

    private final double sequentialSSE;
    private final double parallelSSE;

    private final int sequentialIterations;
    private final int parallelIterations;

    private final double speedup;

    private final List<Double> sequentialIterationTimes;
    private final List<Double> parallelIterationTimes;

    public ExperimentResult(
            int datasetSize,
            int k,
            int threshold,
            double sequentialTime,
            double parallelTime,
            double sequentialSSE,
            double parallelSSE,
            int sequentialIterations,
            int parallelIterations,
            List<Double> sequentialIterationTimes,
            List<Double> parallelIterationTimes) {

        this.datasetSize = datasetSize;
        this.k = k;
        this.threshold = threshold;
        this.sequentialTime = sequentialTime;
        this.parallelTime = parallelTime;
        this.sequentialSSE = sequentialSSE;
        this.parallelSSE = parallelSSE;
        this.sequentialIterations = sequentialIterations;
        this.parallelIterations = parallelIterations;
        this.sequentialIterationTimes = List.copyOf(sequentialIterationTimes);
        this.parallelIterationTimes = List.copyOf(parallelIterationTimes);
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

    public List<Double> getSequentialIterationTimes() {
        return sequentialIterationTimes;
    }

    public List<Double> getParallelIterationTimes() {
        return parallelIterationTimes;
    }

    public double getSequentialAverageIterationTime() {
        return averageTime(sequentialIterationTimes);
    }

    public double getParallelAverageIterationTime() {
        return averageTime(parallelIterationTimes);
    }

    private double averageTime(List<Double> times) {

        if (times.isEmpty()) {
            return 0.0;
        }

        double total = 0.0;

        for (double time : times) {
            total += time;
        }

        return total / times.size();
    }

}
