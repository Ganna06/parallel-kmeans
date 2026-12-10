package com.parallel;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.concurrent.ExecutionException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;

public class ClusteringPanel extends JPanel {

    private final DatasetPanel datasetPanel;

    private final JTextField kField;
    private final JTextField thresholdField;
    private final JTextField maxIterationsField;
    private final JTextField toleranceField;
    private final JTextField seedField;

    private final ScatterPlotPanel sequentialPlot;
    private final ScatterPlotPanel parallelPlot;

    private final JButton runSequentialButton;
    private final JButton runParallelButton;
    private final JButton runBothButton;

    private final JLabel statusLabel;
    private final ClusteringResultsPanel resultsPanel;

    private final JButton previousButton;
    private final JButton nextButton;
    private final JButton resetAnimationButton;
    private final JButton playButton;
    private final JButton pauseButton;

    private final JSlider iterationSlider;
    private final JLabel iterationLabel;

    private final JComboBox<String> speedBox;
    private final Timer animationTimer;

    private KMeansResult sequentialResult;
    private KMeansResult parallelResult;

    private List<Point> currentData = List.of();

    private boolean running = false;

    public ClusteringPanel(DatasetPanel datasetPanel) {

        this.datasetPanel = datasetPanel;

        setLayout(new BorderLayout(15, 15));

        setBorder(BorderFactory.createEmptyBorder(
                20, 20, 20, 20));

        kField = new JTextField("4");
        thresholdField = new JTextField("512");
        maxIterationsField = new JTextField("100");
        toleranceField = new JTextField("0.000001");
        seedField = new JTextField("42");

        JPanel settingsPanel = new JPanel(
                new GridLayout(2, 5, 10, 5));

        settingsPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Clustering Settings"));

        settingsPanel.add(new JLabel("Number of Clusters (K)"));
        settingsPanel.add(new JLabel("Threshold"));
        settingsPanel.add(new JLabel("Max Iterations"));
        settingsPanel.add(new JLabel("Tolerance"));
        settingsPanel.add(new JLabel("Initialization Seed"));

        settingsPanel.add(kField);
        settingsPanel.add(thresholdField);
        settingsPanel.add(maxIterationsField);
        settingsPanel.add(toleranceField);
        settingsPanel.add(seedField);

        runSequentialButton = new JButton("Run Sequential");
        runParallelButton = new JButton("Run Parallel");
        runBothButton = new JButton("Run Both");

        JPanel buttonsPanel = new JPanel(
                new GridLayout(1, 3, 10, 5));

        buttonsPanel.add(runSequentialButton);
        buttonsPanel.add(runParallelButton);
        buttonsPanel.add(runBothButton);

        JPanel topPanel = new JPanel(
                new BorderLayout(10, 10));

        topPanel.add(settingsPanel, BorderLayout.CENTER);
        topPanel.add(buttonsPanel, BorderLayout.SOUTH);

        sequentialPlot = new ScatterPlotPanel();

        sequentialPlot.setBorder(
                BorderFactory.createTitledBorder(
                        "Sequential K-Means"));

        parallelPlot = new ScatterPlotPanel();

        parallelPlot.setBorder(
                BorderFactory.createTitledBorder(
                        "Parallel K-Means"));

        JPanel plotsPanel = new JPanel(
                new GridLayout(1, 2, 15, 15));

        plotsPanel.add(sequentialPlot);
        plotsPanel.add(parallelPlot);

        statusLabel = new JLabel(
                "Generate a dataset to begin.",
                SwingConstants.CENTER);

        previousButton = new JButton("Previous");
        nextButton = new JButton("Next");
        resetAnimationButton = new JButton("Reset Animation");

        playButton = new JButton("Play");
        pauseButton = new JButton("Pause");

        iterationSlider = new JSlider(0, 0, 0);

        iterationLabel = new JLabel(
                "No iteration history",
                SwingConstants.CENTER);

        speedBox = new JComboBox<>(
                new String[]{"0.5x", "1x", "2x", "4x"});

        speedBox.setSelectedItem("1x");

        animationTimer = new Timer(
                700, e -> advanceAnimation());

        JPanel navigationPanel = new JPanel(
                new GridLayout(1, 7, 10, 5));

        navigationPanel.add(previousButton);
        navigationPanel.add(playButton);
        navigationPanel.add(pauseButton);
        navigationPanel.add(nextButton);
        navigationPanel.add(resetAnimationButton);

        navigationPanel.add(new JLabel(
                "Speed:", SwingConstants.RIGHT));

        navigationPanel.add(speedBox);

        JPanel animationPanel = new JPanel(
                new BorderLayout(5, 5));

        animationPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Iteration Controls"));

        animationPanel.add(
                iterationLabel, BorderLayout.NORTH);

        animationPanel.add(
                iterationSlider, BorderLayout.CENTER);

        animationPanel.add(
                navigationPanel, BorderLayout.SOUTH);

        resultsPanel = new ClusteringResultsPanel();

        JPanel bottomPanel = new JPanel(
                new BorderLayout(5, 5));

        bottomPanel.add(
                animationPanel, BorderLayout.NORTH);

        bottomPanel.add(
                resultsPanel, BorderLayout.CENTER);

        bottomPanel.add(
                statusLabel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(plotsPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        DatasetPanel.styleComponents(this);

        runSequentialButton.addActionListener(
                e -> runClustering(true, false));

        runParallelButton.addActionListener(
                e -> runClustering(false, true));

        runBothButton.addActionListener(
                e -> runClustering(true, true));

        previousButton.addActionListener(e -> {

            stopAnimation();

            iterationSlider.setValue(
                    iterationSlider.getValue() - 1);
        });

        nextButton.addActionListener(e -> {

            stopAnimation();

            iterationSlider.setValue(
                    iterationSlider.getValue() + 1);
        });

        resetAnimationButton.addActionListener(e -> {

            stopAnimation();

            iterationSlider.setValue(0);
        });

        iterationSlider.addChangeListener(e ->
                showIteration(iterationSlider.getValue()));

        playButton.addActionListener(
                e -> startAnimation());

        pauseButton.addActionListener(
                e -> stopAnimation());

        speedBox.addActionListener(
                e -> updateAnimationSpeed());

        datasetPanel.addPropertyChangeListener(
                "dataset",
                e -> clearResults());

        clearResults();
    }

    private void runClustering(
            boolean runSequential,
            boolean runParallel) {

        if (running) {
            return;
        }

        List<Point> data = datasetPanel.getDataset();

        if (data.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please generate a dataset first.",
                    "No Dataset",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        try {

            int k = Integer.parseInt(
                    kField.getText().trim());

            int threshold = Integer.parseInt(
                    thresholdField.getText().trim());

            int maxIterations = Integer.parseInt(
                    maxIterationsField.getText().trim());

            double tolerance = Double.parseDouble(
                    toleranceField.getText().trim());

            long seed = Long.parseLong(
                    seedField.getText().trim());

            KMeansConfig config = new KMeansConfig(
                    k,
                    maxIterations,
                    tolerance,
                    seed);

            KMeansValidator.validate(data, config);

            if (threshold <= 0) {

                throw new IllegalArgumentException(
                        "Threshold must be positive.");
            }

            if (k > 8) {

                throw new IllegalArgumentException(
                        "Visualization supports up to 8 clusters.");
            }

            long historySize =
                    (long) data.size() * (maxIterations + 1L);

            if (historySize > 10000000L) {

                throw new IllegalArgumentException(
                        "Reduce dataset size or maximum iterations "
                        + "to limit history memory usage.");
            }

            clearResults();

            currentData = data;

            setRunning(true);

            statusLabel.setText(
                    "Running clustering... Please wait.");

            SwingWorker<KMeansResult[], Void> worker =
                    new SwingWorker<>() {

                @Override
                protected KMeansResult[] doInBackground() {

                    KMeansResult[] results =
                            new KMeansResult[2];

                    if (runSequential) {

                        KMeansSequential sequential =
                                new KMeansSequential();

                        results[0] = sequential.fit(
                                data, config, true);
                    }

                    if (runParallel) {

                        KMeansParallel parallel =
                                new KMeansParallel(threshold);

                        results[1] = parallel.fit(
                                data, config, true);
                    }

                    return results;
                }

                @Override
                protected void done() {

                    try {

                        KMeansResult[] results = get();

                        if (currentData != data) {

                            statusLabel.setText(
                                    "Dataset changed. "
                                    + "Run clustering again.");

                            return;
                        }

                        sequentialResult = results[0];
                        parallelResult = results[1];

                        initializeAnimation();

                        resultsPanel.showResults(
                                sequentialResult,
                                parallelResult);

                        statusLabel.setText(
                                "Clustering completed successfully.");

                    } catch (InterruptedException e) {

                        Thread.currentThread().interrupt();

                        statusLabel.setText(
                                "Clustering interrupted.");

                    } catch (ExecutionException e) {

                        statusLabel.setText(
                                "Clustering failed.");

                        JOptionPane.showMessageDialog(
                                ClusteringPanel.this,
                                e.getCause().getMessage(),
                                "Execution Error",
                                JOptionPane.ERROR_MESSAGE);

                    } finally {

                        setRunning(false);
                    }
                }
            };

            worker.execute();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter valid numeric values.",
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Invalid Input",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setRunning(boolean running) {

        this.running = running;

        runSequentialButton.setEnabled(!running);
        runParallelButton.setEnabled(!running);
        runBothButton.setEnabled(!running);

        kField.setEnabled(!running);
        thresholdField.setEnabled(!running);
        maxIterationsField.setEnabled(!running);
        toleranceField.setEnabled(!running);
        seedField.setEnabled(!running);

        showIteration(iterationSlider.getValue());
    }

    private void clearResults() {

        animationTimer.stop();

        sequentialResult = null;
        parallelResult = null;

        resultsPanel.clearResults();

        currentData = datasetPanel.getDataset();

        sequentialPlot.setData(currentData);
        parallelPlot.setData(currentData);

        if (currentData.isEmpty()) {

            statusLabel.setText(
                    "Generate a dataset to begin.");

        } else {

            statusLabel.setText(
                    "Dataset ready: "
                    + currentData.size() + " points.");
        }

        initializeAnimation();
    }

    private int getHistorySize() {

        int sequentialSize = sequentialResult == null
                ? 0
                : sequentialResult.getIterationHistory().size();

        int parallelSize = parallelResult == null
                ? 0
                : parallelResult.getIterationHistory().size();

        return Math.max(sequentialSize, parallelSize);
    }

    private void initializeAnimation() {

        int historySize = getHistorySize();

        iterationSlider.setMaximum(
                Math.max(0, historySize - 1));

        iterationSlider.setValue(0);

        showIteration(0);
    }

    private void showIteration(int index) {

        int historySize = getHistorySize();

        if (historySize == 0) {

            iterationLabel.setText(
                    "No iteration history");

            iterationSlider.setEnabled(false);

            previousButton.setEnabled(false);
            nextButton.setEnabled(false);
            resetAnimationButton.setEnabled(false);

            playButton.setEnabled(false);
            pauseButton.setEnabled(false);
            speedBox.setEnabled(false);

            return;
        }

        showSnapshot(
                sequentialResult,
                sequentialPlot,
                index);

        showSnapshot(
                parallelResult,
                parallelPlot,
                index);

        if (index == historySize - 1) {

            iterationLabel.setText("Final State");

        } else {

            iterationLabel.setText(
                    "Iteration " + (index + 1)
                    + " / " + (historySize - 1));
        }

        iterationSlider.setEnabled(!running);

        previousButton.setEnabled(
                !running && index > 0);

        nextButton.setEnabled(
                !running && index < historySize - 1);

        resetAnimationButton.setEnabled(
                !running && (index > 0
                || animationTimer.isRunning()));

        playButton.setEnabled(
                !running && !animationTimer.isRunning());

        pauseButton.setEnabled(
                !running && animationTimer.isRunning());

        speedBox.setEnabled(!running);
    }

    private void showSnapshot(
            KMeansResult result,
            ScatterPlotPanel plot,
            int index) {

        if (result == null) {
            return;
        }

        List<IterationSnapshot> history =
                result.getIterationHistory();

        if (history.isEmpty()) {
            return;
        }

        int snapshotIndex = Math.min(
                index, history.size() - 1);

        IterationSnapshot snapshot =
                history.get(snapshotIndex);

        plot.setClustering(
                currentData,
                snapshot.getCentroids(),
                snapshot.getAssignments());
    }

    private void startAnimation() {

        if (running || getHistorySize() == 0) {
            return;
        }

        if (iterationSlider.getValue()
                == iterationSlider.getMaximum()) {

            iterationSlider.setValue(0);
        }

        animationTimer.start();

        showIteration(iterationSlider.getValue());
    }

    private void stopAnimation() {

        animationTimer.stop();

        showIteration(iterationSlider.getValue());
    }

    private void advanceAnimation() {

        int currentIndex = iterationSlider.getValue();

        if (currentIndex < iterationSlider.getMaximum()) {

            iterationSlider.setValue(currentIndex + 1);
        }

        if (iterationSlider.getValue()
                >= iterationSlider.getMaximum()) {

            stopAnimation();
        }
    }

    private void updateAnimationSpeed() {

        String speed = (String) speedBox.getSelectedItem();

        int delay = switch (speed) {

            case "0.5x" -> 1400;
            case "2x" -> 350;
            case "4x" -> 175;
            default -> 700;
        };

        animationTimer.setDelay(delay);
        animationTimer.setInitialDelay(delay);
    }
}