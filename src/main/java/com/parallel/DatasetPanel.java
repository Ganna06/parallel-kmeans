package com.parallel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class DatasetPanel extends JPanel {

    private final JTextField pointsField;
    private final JTextField blobsField;
    private final JTextField spreadField;
    private final JTextField seedField;

    private final JLabel statusLabel;
    private final ScatterPlotPanel scatterPlotPanel;

    private List<Point> dataset = List.of();

    public DatasetPanel() {

        setLayout(new BorderLayout(15, 15));

        setBorder(BorderFactory.createEmptyBorder(
                20, 20, 20, 20));

        pointsField = new JTextField("1000");
        blobsField = new JTextField("4");
        spreadField = new JTextField("2.0");
        seedField = new JTextField("42");

        JPanel settingsPanel = new JPanel();

        settingsPanel.setLayout(
                new GridLayout(0, 1, 5, 8));

        settingsPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Dataset Settings"));

        settingsPanel.add(new JLabel("Number of Points"));
        settingsPanel.add(pointsField);

        settingsPanel.add(new JLabel("Number of Blobs"));
        settingsPanel.add(blobsField);

        settingsPanel.add(new JLabel("Spread"));
        settingsPanel.add(spreadField);

        settingsPanel.add(new JLabel("Random Seed"));
        settingsPanel.add(seedField);

        JButton generateButton = new JButton("Generate Data");
        JButton resetButton = new JButton("Reset");

        settingsPanel.add(generateButton);
        settingsPanel.add(resetButton);

        settingsPanel.setPreferredSize(
                new Dimension(230, 350));

        JPanel leftPanel = new JPanel(new BorderLayout());

        leftPanel.add(settingsPanel, BorderLayout.NORTH);

        statusLabel = new JLabel(
                "No dataset generated.",
                SwingConstants.CENTER);

        JPanel displayPanel = new JPanel(
                new BorderLayout());

        displayPanel.setBackground(Color.WHITE);

        displayPanel.setBorder(
                BorderFactory.createTitledBorder(
                        "Original Dataset"));

        scatterPlotPanel = new ScatterPlotPanel();

        displayPanel.add(
                scatterPlotPanel,
                BorderLayout.CENTER);

        displayPanel.add(
                statusLabel,
                BorderLayout.SOUTH);

        add(leftPanel, BorderLayout.WEST);
        add(displayPanel, BorderLayout.CENTER);

        styleComponents(this);

        generateButton.addActionListener(
                e -> generateDataset());

        resetButton.addActionListener(
                e -> resetDataset());
    }

    private void generateDataset() {

        try {

            int numberOfPoints = Integer.parseInt(
                    pointsField.getText().trim());

            int numberOfBlobs = Integer.parseInt(
                    blobsField.getText().trim());

            double spread = Double.parseDouble(
                    spreadField.getText().trim());

            long seed = Long.parseLong(
                    seedField.getText().trim());

            if (numberOfPoints > 100000) {
                throw new IllegalArgumentException(
                        "Maximum dataset size is 100,000 points.");
            }

            dataset = List.copyOf(
                    DataGenerator.generate(
                            numberOfPoints,
                            numberOfBlobs,
                            spread,
                            seed));

            scatterPlotPanel.setData(dataset);

            firePropertyChange("dataset", null, dataset);

            statusLabel.setText(
                    "Generated points: " + dataset.size());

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

    private void resetDataset() {

        pointsField.setText("1000");
        blobsField.setText("4");
        spreadField.setText("2.0");
        seedField.setText("42");

        dataset = List.of();

        scatterPlotPanel.setData(dataset);

        firePropertyChange("dataset", null, dataset);

        statusLabel.setText(
                "No dataset generated.");
    }

    public List<Point> getDataset() {

        return dataset;
    }
    static void styleComponents(java.awt.Component component) {
        Color navy = new Color(30, 41, 59);
        Color background = new Color(241, 245, 249);
        Color blue = new Color(37, 99, 235);
        component.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        component.setForeground(navy);
        if (component instanceof JPanel panel) {
            panel.setBackground(panel instanceof ScatterPlotPanel
                    || panel instanceof PerformanceChartPanel ? Color.WHITE : background);
            if (panel.getBorder() instanceof javax.swing.border.TitledBorder border) {
                border.setTitleColor(navy);
                border.setTitleFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
                border.setBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)));
                panel.setBackground(Color.WHITE);
            }
        } else if (component instanceof JButton button) {
            boolean primary = button.getText().startsWith("Run")
                    || button.getText().equals("Generate Data")
                    || button.getText().equals("Play");
            button.setBackground(primary ? blue : new Color(226, 232, 240));
            button.setForeground(primary ? Color.WHITE : navy);
            button.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
            button.setFocusPainted(false);
            button.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
            button.setOpaque(true);
            button.setContentAreaFilled(true);
            button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        } else if (component instanceof JTextField field) {
            field.setBackground(Color.WHITE);
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(203, 213, 225)),
                    BorderFactory.createEmptyBorder(4, 7, 4, 7)));
        } else if (component instanceof javax.swing.JTable table) {
            table.setBackground(Color.WHITE);
            table.setGridColor(new Color(226, 232, 240));
            table.setSelectionBackground(new Color(219, 234, 254));
            table.setSelectionForeground(navy);
            table.getTableHeader().setBackground(new Color(226, 232, 240));
            table.getTableHeader().setForeground(navy);
            table.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        } else if (component instanceof javax.swing.JSlider) {
            component.setBackground(background);
        }
        if (component instanceof java.awt.Container container
                && !(component instanceof javax.swing.JComponent jc
                && !(jc instanceof JPanel || jc instanceof javax.swing.JScrollPane
                || jc instanceof javax.swing.JViewport || jc instanceof javax.swing.JSplitPane))) {
            for (java.awt.Component child : container.getComponents()) {
                styleComponents(child);
            }
        }
    }
}