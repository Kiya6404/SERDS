package com.serds.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Shared UI utility methods used by all frames.
 */
public class UIHelper {

    public static final Color RED       = new Color(180, 30, 30);
    public static final Color TEAL      = new Color(0, 100, 100);
    public static final Color ORANGE    = new Color(200, 100, 0);
    public static final Color DARK_BLUE = new Color(30, 50, 100);

    /** Header bar shown at top of every dashboard */
    public static JPanel headerBar(String title, String username, JFrame parent) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(30, 40, 60));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        JLabel lblTitle = new JLabel("AAECC  |  " + title);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        JLabel lblUser = new JLabel("Logged in: " + username);
        lblUser.setForeground(new Color(180, 180, 180));
        lblUser.setFont(new Font("Arial", Font.PLAIN, 11));

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(RED);
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFont(new Font("Arial", Font.BOLD, 11));
        btnLogout.setBorderPainted(false);
        btnLogout.addActionListener(e -> {
            parent.dispose();
            new LoginFrame().setVisible(true);
        });

        right.add(lblUser);
        right.add(btnLogout);
        panel.add(lblTitle, BorderLayout.WEST);
        panel.add(right,    BorderLayout.EAST);
        return panel;
    }

    /** Styled button */
    public static JButton button(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setOpaque(true);
        btn.setBorderPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        return btn;
    }

    //Non-editable table with given column headers 
    public static JTable table(String... columns) {
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable t = new JTable(model);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        t.setRowHeight(22);
        return t;
    }

    //Get the selected model row index from a table (-1 if none) 
    public static int selectedRow(JTable table) {
        int row = table.getSelectedRow();
        return row == -1 ? -1 : table.convertRowIndexToModel(row);
    }

    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "AAECC", JOptionPane.INFORMATION_MESSAGE);
    }

    public static double parseDouble(String s, double def) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return def; }
    }
}
