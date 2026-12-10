package com.parallel;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import java.util.Locale;

import javax.swing.JPanel;

public class PerformanceChartPanel extends JPanel {

    private static final Color SEQUENTIAL_COLOR =
            new Color(37, 99, 235);

    private static final Color PARALLEL_COLOR =
            new Color(22, 163, 74);

    private String title = "";
    private String xLabel = "";
    private String yLabel = "";

    private String firstName = "";
    private String secondName = "";

    private List<String> labels = List.of();
    private List<Double> firstValues = List.of();
    private List<Double> secondValues = List.of();

    private boolean lineChart = false;

    public PerformanceChartPanel() {

        setBackground(Color.WHITE);
    }

    public void setChart(
            String title,
            String xLabel,
            String yLabel,
            List<String> labels,
            List<Double> firstValues,
            List<Double> secondValues,
            String firstName,
            String secondName,
            boolean lineChart) {

        this.title = title;
        this.xLabel = xLabel;
        this.yLabel = yLabel;

        this.labels = List.copyOf(labels);
        this.firstValues = List.copyOf(firstValues);
        this.secondValues = List.copyOf(secondValues);

        this.firstName = firstName;
        this.secondName = secondName;

        this.lineChart = lineChart;

        repaint();
    }

    public void clearChart() {

        labels = List.of();
        firstValues = List.of();
        secondValues = List.of();

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        if (labels.isEmpty()) {

            g2.setColor(new Color(100, 116, 139));

            drawCentered(
                    g2,
                    "No benchmark results available",
                    getWidth() / 2,
                    getHeight() / 2);

            g2.dispose();
            return;
        }

        int left = 75;
        int right = getWidth() - 35;

        int top = 65;
        int bottom = getHeight() - 60;

        int width = right - left;
        int height = bottom - top;

        if (width <= 0 || height <= 0) {

            g2.dispose();
            return;
        }

        double maxValue = 0.0;

        for (double value : firstValues) {
            maxValue = Math.max(maxValue, value);
        }

        for (double value : secondValues) {
            maxValue = Math.max(maxValue, value);
        }

        maxValue = maxValue == 0
                ? 1.0
                : maxValue * 1.15;

        g2.setColor(new Color(30, 41, 59));

        g2.setFont(new Font(
                Font.SANS_SERIF,
                Font.BOLD,
                15));

        drawCentered(
                g2,
                title,
                getWidth() / 2,
                23);

        g2.setFont(new Font(
                Font.SANS_SERIF,
                Font.PLAIN,
                11));

        for (int i = 0; i <= 5; i++) {

            int y = bottom - i * height / 5;

            double value = maxValue * i / 5;

            g2.setColor(new Color(226, 232, 240));

            g2.drawLine(left, y, right, y);

            g2.setColor(new Color(30, 41, 59));

            String tick = String.format(
                    Locale.US, "%.2f", value);

            g2.drawString(
                    tick,
                    left - g2.getFontMetrics()
                            .stringWidth(tick) - 8,
                    y + 4);
        }

        g2.setColor(new Color(100, 116, 139));

        g2.drawLine(left, top, left, bottom);
        g2.drawLine(left, bottom, right, bottom);

        if (lineChart) {

            drawLineSeries(
                    g2,
                    firstValues,
                    SEQUENTIAL_COLOR,
                    left,
                    bottom,
                    width,
                    height,
                    maxValue);

            drawLineSeries(
                    g2,
                    secondValues,
                    PARALLEL_COLOR,
                    left,
                    bottom,
                    width,
                    height,
                    maxValue);

        } else {

            drawBars(
                    g2,
                    left,
                    bottom,
                    width,
                    height,
                    maxValue);
        }

        g2.setColor(new Color(30, 41, 59));

        int labelStep = Math.max(
                1,
                (int) Math.ceil(
                        labels.size() / 8.0));

        for (int i = 0; i < labels.size(); i++) {

            if (i % labelStep != 0
                    && i != labels.size() - 1) {

                continue;
            }

            int x = getXPosition(
                    i, left, width);

            drawCentered(
                    g2,
                    labels.get(i),
                    x,
                    bottom + 18);
        }

        drawCentered(
                g2,
                xLabel,
                (left + right) / 2,
                getHeight() - 15);

        Graphics2D rotated =
                (Graphics2D) g2.create();

        rotated.rotate(-Math.PI / 2);

        drawCentered(
                rotated,
                yLabel,
                -(top + bottom) / 2,
                17);

        rotated.dispose();

        drawLegend(g2);

        g2.dispose();
    }

    private int getXPosition(
            int index,
            int left,
            int width) {

        if (lineChart) {

            if (labels.size() == 1) {
                return left + width / 2;
            }

            return left + (int) (
                    index * (double) width
                    / (labels.size() - 1));
        }

        return left + (int) (
                (index + 0.5) * width
                / labels.size());
    }

    private void drawBars(
            Graphics2D g2,
            int left,
            int bottom,
            int width,
            int height,
            double maxValue) {

        int groupWidth = width / labels.size();

        int barWidth = Math.max(
                1,
                Math.min(65, groupWidth / 3));

        boolean twoSeries =
                !secondValues.isEmpty();

        for (int i = 0; i < firstValues.size(); i++) {

            int x = getXPosition(
                    i, left, width);

            int firstHeight = (int) (
                    firstValues.get(i)
                    / maxValue * height);

            int firstX = twoSeries
                    ? x - barWidth - 2
                    : x - barWidth / 2;

            g2.setColor(SEQUENTIAL_COLOR);

            g2.fillRect(
                    firstX,
                    bottom - firstHeight,
                    barWidth,
                    firstHeight);

            if (twoSeries && i < secondValues.size()) {

                int secondHeight = (int) (
                        secondValues.get(i)
                        / maxValue * height);

                g2.setColor(PARALLEL_COLOR);

                g2.fillRect(
                        x + 2,
                        bottom - secondHeight,
                        barWidth,
                        secondHeight);
            }
        }
    }

    private void drawLineSeries(
            Graphics2D g2,
            List<Double> values,
            Color color,
            int left,
            int bottom,
            int width,
            int height,
            double maxValue) {

        g2.setColor(color);

        g2.setStroke(new BasicStroke(2f));

        int previousX = 0;
        int previousY = 0;

        for (int i = 0; i < values.size(); i++) {

            int x = getXPosition(
                    i, left, width);

            int y = bottom - (int) (
                    values.get(i)
                    / maxValue * height);

            if (i > 0) {

                g2.drawLine(
                        previousX,
                        previousY,
                        x,
                        y);
            }

            g2.fillOval(
                    x - 3,
                    y - 3,
                    6,
                    6);

            previousX = x;
            previousY = y;
        }

        g2.setStroke(new BasicStroke(1f));
    }

    private void drawLegend(Graphics2D g2) {

        FontMetrics fm = g2.getFontMetrics();

        int firstWidth =
                fm.stringWidth(firstName) + 25;

        int secondWidth = secondValues.isEmpty()
                ? 0
                : fm.stringWidth(secondName) + 40;

        int x = (getWidth()
                - firstWidth
                - secondWidth) / 2;

        g2.setColor(SEQUENTIAL_COLOR);
        g2.fillRect(x, 38, 12, 12);

        g2.setColor(new Color(30, 41, 59));
        g2.drawString(firstName, x + 18, 48);

        if (!secondValues.isEmpty()) {

            x += firstWidth + 15;

            g2.setColor(PARALLEL_COLOR);
            g2.fillRect(x, 38, 12, 12);

            g2.setColor(new Color(30, 41, 59));
            g2.drawString(secondName, x + 18, 48);
        }
    }

    private void drawCentered(
            Graphics2D g2,
            String text,
            int x,
            int y) {

        int textWidth = g2.getFontMetrics()
                .stringWidth(text);

        g2.drawString(
                text,
                x - textWidth / 2,
                y);
    }
}