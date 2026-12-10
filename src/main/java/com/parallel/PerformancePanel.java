package com.parallel;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

public class PerformancePanel extends JPanel {

    private final JComboBox<String> experimentBox;

    private final JButton runButton;
    private final JButton resetButton;

    private final JLabel statusLabel;
    private final JLabel settingsLabel;

    private final PerformanceChartPanel runtimeChart;
    private final PerformanceChartPanel speedupChart;
    private final PerformanceChartPanel iterationChart;

    private final JTable resultsTable;
    private final DefaultTableModel tableModel;

    private List<ExperimentResult> currentResults = List.of();

    private int currentExperiment = 0;

    private boolean running = false;

    public PerformancePanel() {

        setLayout(new BorderLayout(10, 10));

        setBorder(BorderFactory.createEmptyBorder(
                15, 15, 15, 15));

        experimentBox = new JComboBox<>(
                new String[] {
                        "Different Dataset Sizes",
                        "Different K Values",
                        "Different Threshold Values"
                });

        runButton = new JButton("Run Benchmarks");
        resetButton = new JButton("Reset");

        JPanel controlsPanel = new JPanel(
                new GridLayout(1, 4, 10, 5));

        controlsPanel.add(new JLabel(
                "Experiment:",
                SwingConstants.RIGHT));

        controlsPanel.add(experimentBox);
        controlsPanel.add(runButton);
        controlsPanel.add(resetButton);

        settingsLabel = new JLabel(
                "", SwingConstants.CENTER);

        JPanel topPanel = new JPanel(
                new BorderLayout(5, 5));

        topPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Benchmark Settings"));

        topPanel.add(
                controlsPanel,
                BorderLayout.NORTH);

        topPanel.add(
                settingsLabel,
                BorderLayout.CENTER);

        runtimeChart = new PerformanceChartPanel();
        speedupChart = new PerformanceChartPanel();
        iterationChart = new PerformanceChartPanel();

        JPanel comparisonCharts = new JPanel(
                new GridLayout(1, 2, 10, 10));

        comparisonCharts.add(runtimeChart);
        comparisonCharts.add(speedupChart);

        JPanel chartsPanel = new JPanel(
                new GridLayout(2, 1, 10, 10));

        chartsPanel.add(comparisonCharts);
        chartsPanel.add(iterationChart);

        String[] columns = {

                "Dataset Size",
                "K",
                "Threshold",
                "Seq Time (ms)",
                "Par Time (ms)",
                "Speedup",
                "Seq SSE",
                "Par SSE",
                "Seq Iterations",
                "Par Iterations",
                "Seq ms/Iter",
                "Par ms/Iter"
        };

        tableModel = new DefaultTableModel(
                columns, 0) {

            @Override
            public boolean isCellEditable(
                    int row, int column) {

                return false;
            }
        };

        resultsTable = new JTable(tableModel);

        resultsTable.setRowHeight(28);

        resultsTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        resultsTable.setAutoResizeMode(
                JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);

        for (int i = 0; i < resultsTable.getColumnCount(); i++) {

            resultsTable.getColumnModel()
                    .getColumn(i)
                    .setPreferredWidth(
                            i == 1 ? 45 : 110);
        }

        JScrollPane tableScroll = new JScrollPane(resultsTable);

        JPanel tablePanel = new JPanel(
                new BorderLayout(5, 5));

        tablePanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Benchmark Results"));

        tablePanel.add(
                new JLabel(
                        "Select a row to view its iteration times.",
                        SwingConstants.CENTER),
                BorderLayout.NORTH);

        tablePanel.add(
                tableScroll,
                BorderLayout.CENTER);

        JSplitPane splitPane = new JSplitPane(
                JSplitPane.VERTICAL_SPLIT,
                chartsPanel,
                tablePanel);

        chartsPanel.setMinimumSize(new java.awt.Dimension(0, 300));

        tablePanel.setMinimumSize(new java.awt.Dimension(0, 120));

        splitPane.setResizeWeight(0.75);

        javax.swing.SwingUtilities.invokeLater(
                () -> splitPane.setDividerLocation(0.75));

        statusLabel = new JLabel(
                "Select an experiment to begin.",
                SwingConstants.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(splitPane, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        DatasetPanel.styleComponents(this);

        experimentBox.addActionListener(e -> {

            clearResults();

            updateSettingsLabel();
        });

        runButton.addActionListener(
                e -> runBenchmarks());

        resetButton.addActionListener(
                e -> clearResults());

        resultsTable.getSelectionModel()
                .addListSelectionListener(e -> {

                    if (!e.getValueIsAdjusting()) {

                        int row = resultsTable.getSelectedRow();

                        if (row >= 0
                                && row < currentResults.size()) {

                            showIterationChart(
                                    currentResults.get(row));
                        }
                    }
                });

        updateSettingsLabel();
    }

    private void updateSettingsLabel() {

        String settings = switch (experimentBox.getSelectedIndex()) {

            case 0 ->

                "N = 10,000 / 50,000 / 100,000"
                        + " | K = 4 | Threshold = 512";

            case 1 ->

                "N = 100,000 | K = 2 / 4 / 8"
                        + " | Threshold = 512";

            default ->

                "N = 100,000 | K = 4"
                        + " | Threshold = 256 / 512 / 1000 / 2048";
        };

        settingsLabel.setText(
                "<html><center>"
                        + settings
                        + "<br>1 Warm-up | 5 Measured Runs"
                        + " | History Disabled"
                        + "</center></html>");
    }

    private void runBenchmarks() {

        if (running) {
            return;
        }

        clearResults();

        currentExperiment = experimentBox.getSelectedIndex();

        int experiment = currentExperiment;

        setRunning(true);

        statusLabel.setText(
                "Running benchmarks... Please wait.");

        SwingWorker<List<ExperimentResult>, Void> worker = new SwingWorker<>() {

            @Override
            protected List<ExperimentResult> doInBackground() {

                return switch (experiment) {

                    case 0 -> Experiments.DiffDatasetSizes(
                            new int[] {
                                    10000,
                                    50000,
                                    100000
                            });

                    case 1 -> Experiments.DiffKs(
                            new int[] { 2, 4, 8 });

                    default -> Experiments.DiffThresholds(
                            new int[] {
                                    256,
                                    512,
                                    1000,
                                    2048
                            });
                };
            }

            @Override
            protected void done() {

                try {

                    currentResults = List.copyOf(get());

                    displayResults();

                    statusLabel.setText(
                            "Benchmarks completed successfully."
                                    + " All measured runs passed "
                                    + "correctness verification.");

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    statusLabel.setText(
                            "Benchmarks interrupted.");

                } catch (ExecutionException e) {

                    statusLabel.setText(
                            "Benchmark execution failed.");

                    JOptionPane.showMessageDialog(
                            PerformancePanel.this,
                            e.getCause().getMessage(),
                            "Benchmark Error",
                            JOptionPane.ERROR_MESSAGE);

                } finally {

                    setRunning(false);
                }
            }
        };

        worker.execute();
    }

    private void displayResults() {

        tableModel.setRowCount(0);

        List<String> labels = new ArrayList<>();

        List<Double> sequentialTimes = new ArrayList<>();

        List<Double> parallelTimes = new ArrayList<>();

        List<Double> speedups = new ArrayList<>();

        for (ExperimentResult result : currentResults) {

            labels.add(getExperimentLabel(result));

            sequentialTimes.add(
                    result.getSequentialTime());

            parallelTimes.add(
                    result.getParallelTime());

            speedups.add(result.getSpeedup());

            tableModel.addRow(new Object[] {

                    result.getDatasetSize(),

                    result.getK(),

                    result.getThreshold(),

                    format(result.getSequentialTime()),

                    format(result.getParallelTime()),

                    format(result.getSpeedup()) + "x",

                    format(result.getSequentialSSE()),

                    format(result.getParallelSSE()),

                    result.getSequentialIterations(),

                    result.getParallelIterations(),

                    format(
                            result.getSequentialAverageIterationTime()),

                    format(
                            result.getParallelAverageIterationTime())
            });
        }

        String xLabel = getXAxisLabel();

        runtimeChart.setChart(

                "Execution Time Comparison",
                xLabel,
                "Time (ms)",
                labels,
                sequentialTimes,
                parallelTimes,
                "Sequential",
                "Parallel",
                false);

        speedupChart.setChart(

                "Speedup Comparison",
                xLabel,
                "Speedup (x)",
                labels,
                speedups,
                List.of(),
                "Speedup",
                "",
                true);

        if (!currentResults.isEmpty()) {

            resultsTable.setRowSelectionInterval(
                    0, 0);

            showIterationChart(
                    currentResults.get(0));
        }
    }

    private void showIterationChart(
            ExperimentResult result) {

        List<Double> sequentialTimes = result.getSequentialIterationTimes();

        List<Double> parallelTimes = result.getParallelIterationTimes();

        int iterations = Math.max(
                sequentialTimes.size(),
                parallelTimes.size());

        List<String> labels = new ArrayList<>();

        for (int i = 1; i <= iterations; i++) {

            labels.add(String.valueOf(i));
        }

        String title =

                "Time per Iteration"
                        + " | N = " + result.getDatasetSize()
                        + " | K = " + result.getK()
                        + " | Threshold = " + result.getThreshold();

        iterationChart.setChart(

                title,
                "Iteration",
                "Time (ms)",
                labels,
                sequentialTimes,
                parallelTimes,
                "Sequential",
                "Parallel",
                true);
    }

    private String getExperimentLabel(
            ExperimentResult result) {

        return switch (currentExperiment) {

            case 0 -> String.format(
                    Locale.US,
                    "%,d",
                    result.getDatasetSize());

            case 1 -> String.valueOf(
                    result.getK());

            default -> String.valueOf(
                    result.getThreshold());
        };
    }

    private String getXAxisLabel() {

        return switch (currentExperiment) {

            case 0 -> "Dataset Size (N)";

            case 1 -> "Number of Clusters (K)";

            default -> "Threshold";
        };
    }

    private String format(double value) {

        return String.format(
                Locale.US,
                "%.3f",
                value);
    }

    private void setRunning(boolean running) {

        this.running = running;

        experimentBox.setEnabled(!running);

        runButton.setEnabled(!running);

        resetButton.setEnabled(!running);
    }

    private void clearResults() {

        currentResults = List.of();

        tableModel.setRowCount(0);

        runtimeChart.clearChart();
        speedupChart.clearChart();
        iterationChart.clearChart();

        statusLabel.setText(
                "Select an experiment to begin.");
    }
}