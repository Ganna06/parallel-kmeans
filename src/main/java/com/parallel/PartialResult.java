package com.parallel;

import java.util.Arrays;

/**
 * Stores the result of assigning a section of the dataset
 * to its nearest centroids.
 *
 * Each Fork/Join task owns its own PartialResult.
 * Partial results can be merged without shared mutable state.
 */
public class PartialResult {

    private final int startIndex;
    private final int endIndex;

    private final double[] sumX;
    private final double[] sumY;
    private final int[] counts;
    private final int[] assignments;

    public PartialResult(int startIndex, int endIndex, int k) {

        if (startIndex < 0 || endIndex < startIndex) {
            throw new IllegalArgumentException(
                    "Invalid dataset range.");
        }

        if (k <= 0) {
            throw new IllegalArgumentException(
                    "K must be positive.");
        }

        this.startIndex = startIndex;
        this.endIndex = endIndex;

        this.sumX = new double[k];
        this.sumY = new double[k];
        this.counts = new int[k];

        this.assignments = new int[endIndex - startIndex];

        Arrays.fill(this.assignments, -1);
    }

    /**
     * Records one point's assignment and updates this task's
     * local cluster accumulators.
     */
    public void recordAssignment(
            int dataIndex,
            int clusterIndex,
            Point point) {

        if (dataIndex < startIndex || dataIndex >= endIndex) {
            throw new IndexOutOfBoundsException(
                    "Point index is outside this partial result's range.");
        }

        if (clusterIndex < 0 || clusterIndex >= counts.length) {
            throw new IndexOutOfBoundsException(
                    "Invalid cluster index.");
        }

        if (point == null) {
            throw new IllegalArgumentException(
                    "Point must not be null.");
        }

        int localIndex = dataIndex - startIndex;

        if (assignments[localIndex] != -1) {
            throw new IllegalStateException(
                    "Point has already been assigned.");
        }

        assignments[localIndex] = clusterIndex;

        sumX[clusterIndex] += point.getX();
        sumY[clusterIndex] += point.getY();
        counts[clusterIndex]++;
    }

    /**
     * Combines two adjacent partial results.
     *
     * Returns a new PartialResult instead of modifying either
     * input, keeping the reduction operation safe.
     */
    public PartialResult merge(PartialResult other) {

        if (other == null) {
            throw new IllegalArgumentException(
                    "Partial result must not be null.");
        }

        if (this.endIndex != other.startIndex) {
            throw new IllegalArgumentException(
                    "Partial results must represent adjacent ranges.");
        }

        if (this.counts.length != other.counts.length) {
            throw new IllegalArgumentException(
                    "Partial results must have the same number of clusters.");
        }

        PartialResult merged = new PartialResult(
                this.startIndex,
                other.endIndex,
                this.counts.length);

        for (int i = 0; i < counts.length; i++) {
            merged.sumX[i] = this.sumX[i] + other.sumX[i];
            merged.sumY[i] = this.sumY[i] + other.sumY[i];
            merged.counts[i] = this.counts[i] + other.counts[i];
        }

        System.arraycopy(
                this.assignments, 0,
                merged.assignments, 0,
                this.assignments.length);

        System.arraycopy(
                other.assignments, 0,
                merged.assignments, this.assignments.length,
                other.assignments.length);

        return merged;
    }

    public int getStartIndex() {
        return startIndex;
    }

    public int getEndIndex() {
        return endIndex;
    }

    public int getK() {
        return counts.length;
    }

    public double[] getSumX() {
        return sumX.clone();
    }

    public double[] getSumY() {
        return sumY.clone();
    }

    public int[] getCounts() {
        return counts.clone();
    }

    public int[] getAssignments() {
        return assignments.clone();
    }
}
