package com.parallel;

import java.awt.Color;
import java.awt.Font;

import javax.swing.UIManager;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;

public final class UITheme {

    public static final Color BACKGROUND =
            new Color(241, 245, 249);

    public static final Color SURFACE =
            Color.WHITE;

    public static final Color PRIMARY =
            new Color(37, 99, 235);

    public static final Color NAVY =
            new Color(20, 36, 61);

    public static final Color SUCCESS =
            new Color(22, 163, 74);

    public static final Color TEXT =
            new Color(30, 41, 59);

    public static final Color MUTED =
            new Color(100, 116, 139);

    public static final Color BORDER =
            new Color(203, 213, 225);

    private UITheme() {
    }

    public static void apply() {

        FontUIResource font = new FontUIResource(
                "Segoe UI", Font.PLAIN, 13);

        for (Object key : UIManager.getDefaults().keySet()) {

            if (UIManager.get(key) instanceof FontUIResource) {
                UIManager.put(key, font);
            }
        }

        UIManager.put("Panel.background", BACKGROUND);

        UIManager.put("Label.foreground", TEXT);

        UIManager.put("Button.background", PRIMARY);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.font",
                new Font("Segoe UI", Font.BOLD, 13));

        UIManager.put("TextField.background", SURFACE);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", TEXT);

        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("ComboBox.foreground", TEXT);

        UIManager.put("TabbedPane.background", BACKGROUND);
        UIManager.put("TabbedPane.foreground", NAVY);
        UIManager.put("TabbedPane.selected", SURFACE);

        UIManager.put("Table.background", SURFACE);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.gridColor", BORDER);

        UIManager.put("Table.selectionBackground",
                new ColorUIResource(219, 234, 254));

        UIManager.put("Table.selectionForeground", NAVY);

        UIManager.put("TableHeader.background", NAVY);
        UIManager.put("TableHeader.foreground", Color.WHITE);

        UIManager.put("TableHeader.font",
                new Font("Segoe UI", Font.BOLD, 12));

        UIManager.put("TitledBorder.titleColor", NAVY);

        UIManager.put("ScrollPane.background", BACKGROUND);
    }
}