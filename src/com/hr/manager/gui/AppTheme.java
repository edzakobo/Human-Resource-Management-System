package com.hr.manager.gui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

public final class AppTheme {
    public static final Color BACKGROUND = new Color(246, 247, 250);
    public static final Color SURFACE = Color.WHITE;
    public static final Color PRIMARY = new Color(92, 43, 84);
    public static final Color PRIMARY_DARK = new Color(57, 29, 62);
    public static final Color ACCENT = new Color(30, 122, 118);
    public static final Color WARNING = new Color(194, 120, 44);
    public static final Color TEXT = new Color(39, 45, 54);
    public static final Color MUTED = new Color(101, 111, 124);

    private AppTheme() {
    }

    public static JPanel page() {
        JPanel panel = new JPanel();
        panel.setBackground(BACKGROUND);
        panel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        return panel;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 25));
        label.setForeground(PRIMARY_DARK);
        return label;
    }

    public static JLabel section(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(PRIMARY);
        return label;
    }

    public static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(MUTED);
        return label;
    }

    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(PRIMARY);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        return button;
    }

    public static JButton accentButton(String text) {
        JButton button = primaryButton(text);
        button.setBackground(ACCENT);
        return button;
    }

    public static JButton warningButton(String text) {
        JButton button = primaryButton(text);
        button.setBackground(WARNING);
        return button;
    }

    public static void soften(JComponent component) {
        component.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(221, 225, 232)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
    }
}
