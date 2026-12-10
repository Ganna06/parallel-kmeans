package com.parallel;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

import javax.swing.JPanel;

public class ScatterPlotPanel extends JPanel {

    private List<Point> data = List.of();

    private List<Point> centroids = List.of();

    private int[] assignments;

    private static final Color[] CLUSTER_COLORS = {
            new Color(37, 99, 235),
            new Color(220, 38, 38),
            new Color(22, 163, 74),
            new Color(234, 88, 12),
            new Color(147, 51, 234),
            new Color(8, 145, 178),
            new Color(219, 39, 119),
            new Color(161, 98, 7)
    };

    public ScatterPlotPanel() {

        setBackground(Color.WHITE);

        setPreferredSize(new Dimension(600, 500));
    }

    public void setData(List<Point> data) {

        this.data = List.copyOf(data);

        this.centroids = List.of();

        this.assignments = null;

        repaint();
    }

    public void setClustering(
            List<Point> data,
            List<Point> centroids,
            int[] assignments) {

        if (data.size() != assignments.length) {
            throw new IllegalArgumentException(
                    "Invalid assignments length.");
        }

        for (int assignment : assignments) {
            if (assignment < 0
                    || assignment >= centroids.size()) {
                throw new IllegalArgumentException(
                        "Invalid cluster assignment.");
            }
        }

        this.data = List.copyOf(data);

        this.centroids = List.copyOf(centroids);

        this.assignments = assignments.clone();

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        try {

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);

            if (data.isEmpty()) {

                g2.setColor(new Color(100, 116, 139));

                String message = "No data to display";

                FontMetrics fm = g2.getFontMetrics();

                g2.drawString(
                        message,
                        (getWidth() - fm.stringWidth(message)) / 2,
                        getHeight() / 2);

                return;
            }

            int padding = 55;

            int plotWidth = getWidth() - 2 * padding;

            int plotHeight = getHeight() - 2 * padding;

            if (plotWidth <= 0 || plotHeight <= 0) {
                return;
            }

            double minX = Double.POSITIVE_INFINITY;
            double maxX = Double.NEGATIVE_INFINITY;

            double minY = Double.POSITIVE_INFINITY;
            double maxY = Double.NEGATIVE_INFINITY;

            for (Point point : data) {

                minX = Math.min(minX, point.getX());
                maxX = Math.max(maxX, point.getX());

                minY = Math.min(minY, point.getY());
                maxY = Math.max(maxY, point.getY());
            }

            double rangeX = Math.max(maxX - minX, 1.0);
            double rangeY = Math.max(maxY - minY, 1.0);

            double scale = Math.min(
                    plotWidth / rangeX,
                    plotHeight / rangeY);

            double offsetX = padding
                    + (plotWidth - rangeX * scale) / 2;

            double offsetY = padding
                    + (plotHeight - rangeY * scale) / 2;


            g2.setColor(new Color(226, 232, 240));

            for (int i = 0; i <= 10; i++) {

                int x = padding + i * plotWidth / 10;

                int y = padding + i * plotHeight / 10;

                g2.drawLine(
                        x, padding,
                        x, padding + plotHeight);

                g2.drawLine(
                        padding, y,
                        padding + plotWidth, y);
            }

            g2.setColor(new Color(100, 116, 139));

            g2.drawRect(
                    padding,
                    padding,
                    plotWidth,
                    plotHeight);


            g2.drawString(
                    "X Coordinate",
                    getWidth() / 2 - 35,
                    getHeight() - 15);

            Graphics2D yLabel = (Graphics2D) g2.create();

            yLabel.rotate(-Math.PI / 2);

            yLabel.drawString(
                    "Y Coordinate",
                    -getHeight() / 2 - 35,
                    20);

            yLabel.dispose();


            int pointSize = data.size() > 10000 ? 3 : 6;

            for (int i = 0; i < data.size(); i++) {

                Point point = data.get(i);

                int x = (int) Math.round(
                        offsetX
                        + (point.getX() - minX) * scale);

                int y = (int) Math.round(
                        offsetY
                        + (maxY - point.getY()) * scale);

                if (assignments == null) {

                    g2.setColor(new Color(120, 130, 145));

                } else {

                    int clusterIndex = assignments[i];

                    g2.setColor(
                            CLUSTER_COLORS[
                                    clusterIndex
                                    % CLUSTER_COLORS.length]);
                }

                g2.fillOval(
                        x - pointSize / 2,
                        y - pointSize / 2,
                        pointSize,
                        pointSize);
            }


            g2.setStroke(new BasicStroke(3));

            for (int i = 0; i < centroids.size(); i++) {

                Point centroid = centroids.get(i);

                int x = (int) Math.round(
                        offsetX
                        + (centroid.getX() - minX) * scale);

                int y = (int) Math.round(
                        offsetY
                        + (maxY - centroid.getY()) * scale);

                g2.setColor(new Color(15, 23, 42));

                g2.drawLine(x - 7, y - 7, x + 7, y + 7);

                g2.drawLine(x - 7, y + 7, x + 7, y - 7);

                g2.drawString(
                        "C" + (i + 1),
                        x + 10,
                        y - 10);
            }

        } finally {

            g2.dispose();
        }
    }
}