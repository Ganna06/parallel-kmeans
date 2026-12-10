package com.parallel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class ClusteringResultsPanel extends JPanel {

    private final JLabel sequentialTime;
    private final JLabel sequentialSSE;
    private final JLabel sequentialIterations;
    private final JLabel sequentialClusters;

    private final JLabel parallelTime;
    private final JLabel parallelSSE;
    private final JLabel parallelIterations;
    private final JLabel parallelClusters;

    private final JLabel speedupLabel;
    private final JLabel correctnessLabel;

    private static final double COMPARISON_TOLERANCE = 1e-9;

    public ClusteringResultsPanel() {

        setLayout(new BorderLayout(10, 5));

        setBorder(BorderFactory.createTitledBorder(
                "Clustering Results"));

        sequentialTime = new JLabel("Execution Time: --");
        sequentialSSE = new JLabel("SSE: --");
        sequentialIterations = new JLabel("Iterations: --");
        sequentialClusters = new JLabel("Clusters: --");

        parallelTime = new JLabel("Execution Time: --");
        parallelSSE = new JLabel("SSE: --");
        parallelIterations = new JLabel("Iterations: --");
        parallelClusters = new JLabel("Clusters: --");

        JPanel sequentialPanel = new JPanel(
                new GridLayout(2, 2, 10, 5));

        sequentialPanel.setBorder(
                BorderFactory.createTitledBorder("Sequential"));

        sequentialPanel.add(sequentialTime);
        sequentialPanel.add(sequentialSSE);
        sequentialPanel.add(sequentialIterations);
        sequentialPanel.add(sequentialClusters);

        JPanel parallelPanel = new JPanel(
                new GridLayout(2, 2, 10, 5));

        parallelPanel.setBorder(
                BorderFactory.createTitledBorder("Parallel"));

        parallelPanel.add(parallelTime);
        parallelPanel.add(parallelSSE);
        parallelPanel.add(parallelIterations);
        parallelPanel.add(parallelClusters);

        JPanel resultsPanel = new JPanel(
                new GridLayout(1, 2, 10, 5));

        resultsPanel.add(sequentialPanel);
        resultsPanel.add(parallelPanel);

        speedupLabel = new JLabel(
                "Speedup: --", SwingConstants.CENTER);

        correctnessLabel = new JLabel(
                "Correctness: --", SwingConstants.CENTER);

        JPanel comparisonPanel = new JPanel(
                new GridLayout(1, 2, 10, 5));

        comparisonPanel.add(speedupLabel);
        comparisonPanel.add(correctnessLabel);

        JLabel timingNote = new JLabel(
                "Execution times include iteration history recording.",
                SwingConstants.CENTER);

        timingNote.setForeground(Color.GRAY);

        JPanel bottomPanel = new JPanel(
                new GridLayout(2, 1, 5, 5));

        bottomPanel.add(comparisonPanel);
        bottomPanel.add(timingNote);

        add(resultsPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        DatasetPanel.styleComponents(this);
        sequentialPanel.setBackground(new Color(239, 246, 255));
        parallelPanel.setBackground(new Color(240, 253, 244));
        speedupLabel.setFont(speedupLabel.getFont().deriveFont(java.awt.Font.BOLD));
        correctnessLabel.setFont(correctnessLabel.getFont().deriveFont(java.awt.Font.BOLD));
        timingNote.setForeground(new Color(100, 116, 139));

        clearResults();
    }

    public void showResults(
            KMeansResult sequentialResult,
            KMeansResult parallelResult) {

        clearResults();

        if (sequentialResult != null) {

            sequentialTime.setText(String.format(
                    Locale.US,
                    "Execution Time: %.3f ms",
                    sequentialResult.getExecutionTimeNanos()
                            / 1_000_000.0));

            sequentialSSE.setText(String.format(
                    Locale.US,
                    "SSE: %.3f",
                    sequentialResult.getSSE()));

            sequentialIterations.setText(
                    "Iterations: "
                    + sequentialResult.getIterations());

            sequentialClusters.setText(
                    "Clusters: "
                    + sequentialResult.getCentroids().size());
        }

        if (parallelResult != null) {

            parallelTime.setText(String.format(
                    Locale.US,
                    "Execution Time: %.3f ms",
                    parallelResult.getExecutionTimeNanos()
                            / 1_000_000.0));

            parallelSSE.setText(String.format(
                    Locale.US,
                    "SSE: %.3f",
                    parallelResult.getSSE()));

            parallelIterations.setText(
                    "Iterations: "
                    + parallelResult.getIterations());

            parallelClusters.setText(
                    "Clusters: "
                    + parallelResult.getCentroids().size());
        }

        if (sequentialResult != null
                && parallelResult != null) {

            showComparison(
                    sequentialResult,
                    parallelResult);
        }
    }

    private void showComparison(
            KMeansResult sequential,
            KMeansResult parallel) {

        if (parallel.getExecutionTimeNanos() > 0) {

            double speedup =
                    (double) sequential.getExecutionTimeNanos()
                    / parallel.getExecutionTimeNanos();

            speedupLabel.setText(String.format(
                    Locale.US,
                    "Speedup: %.3fx",
                    speedup));
        }

        boolean centroidsMatch = compareCentroids(
                sequential.getCentroids(),
                parallel.getCentroids());

        boolean assignmentsMatch = Arrays.equals(
                sequential.getAssignments(),
                parallel.getAssignments());

        boolean sseMatch = approximatelyEqual(
                sequential.getSSE(),
                parallel.getSSE());

        boolean iterationsMatch =
                sequential.getIterations()
                == parallel.getIterations();

        boolean resultsMatch =
                centroidsMatch
                && assignmentsMatch
                && sseMatch
                && iterationsMatch;

        if (resultsMatch) {

            correctnessLabel.setText(
                    "Correctness: Results Match");

            correctnessLabel.setForeground(
                    new Color(0, 128, 0));

        } else {

            correctnessLabel.setText(
                    "Correctness: Results Differ");

            correctnessLabel.setForeground(Color.RED);
        }

        correctnessLabel.setToolTipText(
                "<html>"
                + "Centroids Match: " + centroidsMatch
                + "<br>Assignments Match: " + assignmentsMatch
                + "<br>SSE Match: " + sseMatch
                + "<br>Iterations Match: " + iterationsMatch
                + "</html>");
    }

    private boolean compareCentroids(
            List<Point> first,
            List<Point> second) {

        if (first.size() != second.size()) {
            return false;
        }

        for (int i = 0; i < first.size(); i++) {

            Point a = first.get(i);
            Point b = second.get(i);

            if (!approximatelyEqual(a.getX(), b.getX())
                    || !approximatelyEqual(a.getY(), b.getY())) {

                return false;
            }
        }

        return true;
    }

    private boolean approximatelyEqual(
            double a, double b) {

        if (!Double.isFinite(a)
                || !Double.isFinite(b)) {

            return false;
        }

        double scale = Math.max(
                1.0,
                Math.max(Math.abs(a), Math.abs(b)));

        return Math.abs(a - b)
                <= COMPARISON_TOLERANCE * scale;
    }

    public void clearResults() {

        sequentialTime.setText("Execution Time: --");
        sequentialSSE.setText("SSE: --");
        sequentialIterations.setText("Iterations: --");
        sequentialClusters.setText("Clusters: --");

        parallelTime.setText("Execution Time: --");
        parallelSSE.setText("SSE: --");
        parallelIterations.setText("Iterations: --");
        parallelClusters.setText("Clusters: --");

        speedupLabel.setText("Speedup: --");

        correctnessLabel.setText("Correctness: --");
        correctnessLabel.setForeground(Color.DARK_GRAY);
        correctnessLabel.setToolTipText(null);
    }
}