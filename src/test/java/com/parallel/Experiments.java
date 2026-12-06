package com.parallel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class Experiments {

    private static final int WARMUP_RUNS = 1;
    private static final int MEASURED_RUNS = 5;

    private static final int[] DATASET_SIZES = {
            10_000, 50_000, 100_000
    };

    private static final int[] THRESHOLDS = {
            256, 512, 1000, 2048
    };

    private static final int[] KS= {
            2, 4, 8
    };
    
    public static void main(String[] args) {

            
        System.out.println("\n----------------------------------------------Testing Different Dataset Sizes--------------------------------------------------------\n");

        List<ExperimentResult> experimentResult1 = new ArrayList<>(DiffDatasetSizes(DATASET_SIZES));
        printResults(experimentResult1);

        System.out.println("\n-----------------------------------------------Testing Different K Values------------------------------------------------------------\n");

        List<ExperimentResult> experimentResult2 = new ArrayList<>(DiffKs(KS));
        printResults(experimentResult2);
   
        System.out.println("\n-----------------------------------------------Testing Different Threshold Values-----------------------------------------------------\n");

        List<ExperimentResult> experimentResult3 = new ArrayList<>(DiffThresholds(THRESHOLDS));
        printResults(experimentResult3);

        
    }

    private static ExperimentResult runBenchmark(int size , int k , int threshold) {

        List<Point> data = DataGenerator.generate(size, k, 10.0, 42L);

        KMeansConfig config = new KMeansConfig(k, 100, 0.000001, 42L);

        KMeansSequential sequential = new KMeansSequential();

        KMeansParallel parallel = new KMeansParallel(threshold);

        // Warm up the sequential implementation.
        for (int i = 0; i < WARMUP_RUNS; i++) {
            sequential.fit(data, config);
        }

        // Warm up parallel .
        for (int i = 0; i < WARMUP_RUNS; i++) {
            parallel.fit(data, config);
        }
        

        //sequential
        double sequentialAverage = 0.0;
        double sequentialSSE = 0.0;
        int sequentialIterations = 0;  
        KMeansResult sequentialResult = null;

        for (int i = 0; i < MEASURED_RUNS; i++) {
            sequentialResult = sequential.fit(data, config);
            sequentialAverage += sequentialResult.getExecutionTimeNanos();
            sequentialSSE = sequentialResult.getSSE();
            sequentialIterations = sequentialResult.getIterations();   
        }

        sequentialAverage /= MEASURED_RUNS;


        //parallel
        double parallelAverage = 0.0;
        double parallelSSE = 0.0;
        int ParallelIterations = 0;
        KMeansResult parallelResult = null;

        for (int i = 0; i < MEASURED_RUNS; i++) {
            parallelResult = parallel.fit(data, config);
            parallelAverage += parallelResult.getExecutionTimeNanos();
            parallelSSE = parallelResult.getSSE();
            ParallelIterations = parallelResult.getIterations();
        }

        parallelAverage /= MEASURED_RUNS;
        parallelAverage /= 1_000_000.0;
        sequentialAverage /= 1_000_000.0;

        boolean matches = resultsMatch(sequentialResult,parallelResult);
        if (!matches) {
            throw new AssertionError(
                    "Parallel result differs from sequential result. "
                            + "Dataset size: " + size
                            + ", threshold: " + threshold
                            + ", k: " + k);
        }
        

        ExperimentResult experimentResult1 = new ExperimentResult(
                size,
                k,
                threshold,
                sequentialAverage, 
                parallelAverage,
                sequentialSSE,
                parallelSSE,
                sequentialIterations,
                ParallelIterations
        );

        return experimentResult1;

    }

    public static List<ExperimentResult> DiffDatasetSizes(int[] datasetSize) {

        List<ExperimentResult> experimentResults = new ArrayList<>();
        int k = 4; // Fixed k for this experiment
        int threshold = 512; // Fixed threshold for this experiment
       
        for (int size : datasetSize) {
            experimentResults.add(runBenchmark(size, k, threshold));
        }

        return experimentResults;
        
    }

    public static List<ExperimentResult> DiffKs(int[] KS) {
        List<ExperimentResult> experimentResults = new ArrayList<>();
        int size = 100_000; // Fixed dataset size for this experiment
        int threshold = 512; // Fixed threshold for this experiment

        for (int k : KS) {
            experimentResults.add(runBenchmark(size, k, threshold));
        }

        return experimentResults;
        
    }


    public static List<ExperimentResult> DiffThresholds(int[] thresholds) {
        List<ExperimentResult> experimentResults = new ArrayList<>();
        int size = 100_000; // Fixed dataset size for this experiment
        int k = 4; // Fixed number of clusters for this experiment

        for (int threshold : thresholds) {
            experimentResults.add(runBenchmark(size, k, threshold));
        }

        return experimentResults;
        
    }

    private static void printResults(List<ExperimentResult> experimentResults) {
        System.out.printf(
                " %-12s  %-2s %-25s %-20s %-15s %-15s %-15s %-15s %-20s %-20s %n%n",
                "Dataset Size", "K", "Threshold in Parallel", "Sequential Time", "Parallel Time", "Speedup", "Sequential SSE", "Parallel SSE", "Sequential Iterations", "Parallel Iterations"
                
        );

        for (ExperimentResult result : experimentResults) {
            System.out.printf(
                    " %-12d  %-2d %-25d %-20.3f %-15.3f %-15.3f %-15.3f %-15.3f %-20d %-20d %n",
                    result.getDatasetSize(),
                    result.getK(),
                    result.getThreshold(),
                    result.getSequentialTime(),
                    result.getParallelTime(),
                    result.getSpeedup(),
                    result.getSequentialSSE(),
                    result.getParallelSSE(),
                    result.getSequentialIterations(),
                    result.getParallelIterations()
            );
        }
    }


    

    private static boolean resultsMatch(KMeansResult expected,KMeansResult actual) {

        if (expected.getIterations() != actual.getIterations()) {
            return false;
        }

        if (!Arrays.equals(expected.getAssignments(),actual.getAssignments())) {
            return false;
        }

        if (Math.abs(expected.getSSE() - actual.getSSE()) > 0.000001) {
            return false;
        }

        List<Point> expectedCentroids = expected.getCentroids();
        List<Point> actualCentroids = actual.getCentroids();

        if (expectedCentroids.size() != actualCentroids.size()) {
            return false;
        }

        for (int i = 0; i < expectedCentroids.size(); i++) {

            Point first = expectedCentroids.get(i);
            Point second = actualCentroids.get(i);

            if (Math.abs(first.getX() - second.getX()) > 0.000001
                    || Math.abs(first.getY() - second.getY()) > 0.000001) {
                return false;
            }
        }

        return true;
    }
}

