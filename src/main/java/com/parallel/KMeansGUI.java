package com.parallel;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

public class KMeansGUI extends JFrame {

    public KMeansGUI() {

        setTitle("Parallel K-Means Clustering");

        setSize(1400, 900);

        setMinimumSize(new Dimension(1000, 700));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        JPanel header = new JPanel(
                new BorderLayout(0, 5));

        header.setBackground(UITheme.NAVY);

        header.setBorder(
                BorderFactory.createEmptyBorder(
                        16, 24, 16, 24));

        JLabel title = new JLabel(
                "Parallel K-Means Clustering");

        title.setFont(
                new Font("Segoe UI", Font.BOLD, 24));

        title.setForeground(UITheme.SURFACE);

        JLabel subtitle = new JLabel(
                "Interactive Visualization & Performance Analysis");

        subtitle.setFont(
                new Font("Segoe UI", Font.PLAIN, 13));

        subtitle.setForeground(UITheme.BORDER);

        header.add(title, BorderLayout.NORTH);
        header.add(subtitle, BorderLayout.SOUTH);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.setFont(
                new Font("Segoe UI", Font.BOLD, 13));

        DatasetPanel datasetPanel =
                new DatasetPanel();

        ClusteringPanel clusteringPanel =
                new ClusteringPanel(datasetPanel);

        PerformancePanel performancePanel =
                new PerformancePanel();

        tabbedPane.addTab(
                "Dataset Generation",
                datasetPanel);

        tabbedPane.addTab(
                "Clustering Visualization",
                clusteringPanel);

        tabbedPane.addTab(
                "Performance Analysis",
                performancePanel);

        add(header, BorderLayout.NORTH);

        add(tabbedPane, BorderLayout.CENTER);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            UITheme.apply();

            KMeansGUI gui = new KMeansGUI();

            gui.setVisible(true);
        });
    }
}