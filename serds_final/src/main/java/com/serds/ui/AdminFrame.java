package com.serds.ui;

import com.serds.db.DBHelper;
import com.serds.model.Admin;
import com.serds.util.IncidentLogger;
import com.serds.util.SERDSException;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class AdminFrame extends JFrame {

    private final Admin currentUser;
    private JTable userTable     = UIHelper.table("User ID","Full Name","Username","Status","Roles");
private JTable incidentTable = UIHelper.table("ID","Type","Alert","Priority","Status","Sub-city","Time","Reports");
private JTable auditTable    = UIHelper.table("Actor","Action","Target","Detail","Time");
    private JTextArea txtLog     = new JTextArea();
    private List<String[]> users = new ArrayList<>();
    private List<com.serds.model.Incident> incidents = new java.util.ArrayList<>();

    public AdminFrame(Admin user) {
        this.currentUser = user;
        setTitle("AAECC — " + user.getDashboardTitle());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 750);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(UIHelper.headerBar(user.getDashboardTitle(), user.getFullName(), this), BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("User Management", usersTab());
        tabs.addTab("All Incidents",   incidentsTab());
        tabs.addTab("Incident Log",    logTab());
        tabs.addTab("Audit Log",       auditTab());
        add(tabs, BorderLayout.CENTER);
        loadUsers();
        loadIncidents();
        loadLog();
        loadAudit();
        setVisible(true);
    }

    // users tab

    private JPanel usersTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Add user form
        JPanel addForm = new JPanel(new GridBagLayout());
        addForm.setBorder(BorderFactory.createTitledBorder("Add New User"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6); c.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtFullName = new JTextField(16);
        JTextField txtUsername = new JTextField(12);
        JTextField txtPassword = new JTextField(12);
        JComboBox<String> cmbRole = new JComboBox<>(new String[]{
                "CALL_OPERATOR","DISPATCHER","RESPONDER","ADMIN"});

        c.gridx=0; c.gridy=0; addForm.add(new JLabel("Full Name:"), c);
        c.gridx=1;             addForm.add(txtFullName, c);
        c.gridx=2;             addForm.add(new JLabel("Username:"), c);
        c.gridx=3;             addForm.add(txtUsername, c);
        c.gridx=0; c.gridy=1; addForm.add(new JLabel("Password:"), c);
        c.gridx=1;             addForm.add(txtPassword, c);
        c.gridx=2;             addForm.add(new JLabel("Role:"), c);
        c.gridx=3;             addForm.add(cmbRole, c);

        JButton btnAdd = UIHelper.button("Add User", new Color(0, 140, 0));
        btnAdd.addActionListener(e -> {
            String fn = txtFullName.getText().trim();
            String un = txtUsername.getText().trim();
            String pw = txtPassword.getText().trim();
            if (fn.isEmpty() || un.isEmpty() || pw.isEmpty()) {
                UIHelper.error(this, "Fill all fields."); return;
            }
            try {
                DBHelper.addUser("U-" + System.currentTimeMillis(),
                        fn, un, pw, (String) cmbRole.getSelectedItem());
                UIHelper.info(this, "User added: " + un);
                txtFullName.setText(""); txtUsername.setText(""); txtPassword.setText("");
                loadUsers();
            } catch (SERDSException ex) { UIHelper.error(this, ex.getMessage()); }
        });

        c.gridx=0; c.gridy=2; c.gridwidth=4; addForm.add(btnAdd, c);

        // Action buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnRefresh  = UIHelper.button("Refresh",  UIHelper.TEAL);
        JButton btnEnable   = UIHelper.button("Activate", new Color(0, 140, 0));
        JButton btnDisable  = UIHelper.button("Deactivate", UIHelper.ORANGE);
        JButton btnDelete   = UIHelper.button("Delete",   UIHelper.RED);

        btnRefresh.addActionListener(e -> loadUsers());
        btnEnable.addActionListener(e  -> toggleUser(true));
        btnDisable.addActionListener(e -> toggleUser(false));
        btnDelete.addActionListener(e  -> deleteUser());

        btns.add(btnRefresh); btns.add(btnEnable); btns.add(btnDisable); btns.add(btnDelete);

        JPanel top = new JPanel(new BorderLayout(4, 4));
        top.add(addForm, BorderLayout.CENTER);
        top.add(btns,    BorderLayout.SOUTH);

        p.add(top,                         BorderLayout.NORTH);
        p.add(new JScrollPane(userTable),  BorderLayout.CENTER);
        return p;
    }

    private void loadUsers() {
        try {
            users = DBHelper.getAllUsers();
            DefaultTableModel m = (DefaultTableModel) userTable.getModel();
            m.setRowCount(0);
            for (String[] r : users) m.addRow(r);
        } catch (SERDSException e) { UIHelper.error(this, e.getMessage()); }
    }

    private void toggleUser(boolean enable) {
        int row = UIHelper.selectedRow(userTable);
        if (row < 0) { UIHelper.info(this, "Select a user first."); return; }
        String uid = users.get(row)[0];
        String uname = users.get(row)[2];
        if (uname.equals(currentUser.getUsername())) {
            UIHelper.error(this, "You cannot deactivate your own account."); return;
        }
        try {
            DBHelper.toggleUserActive(uid, enable, currentUser.getUsername());
            UIHelper.info(this, uname + " is now " + (enable ? "active" : "disabled") + ".");
            loadUsers();
        } catch (SERDSException e) { UIHelper.error(this, e.getMessage()); }
    }

    private void deleteUser() {
        int row = UIHelper.selectedRow(userTable);
        if (row < 0) { UIHelper.info(this, "Select a user first."); return; }
        String uid   = users.get(row)[0];
        String uname = users.get(row)[2];
        if (uname.equals(currentUser.getUsername())) {
            UIHelper.error(this, "You cannot delete your own account."); return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete user " + uname + "? This cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            DBHelper.deleteUser(uid, currentUser.getUsername());
            UIHelper.info(this, "User deleted: " + uname);
            loadUsers();
        } catch (SERDSException e) { UIHelper.error(this, e.getMessage()); }
    }

    // incident tab 

    private JPanel incidentsTab() {
    JPanel p = new JPanel(new BorderLayout(8, 8));
    p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    JButton btnRefresh = UIHelper.button("Refresh",      UIHelper.TEAL);
    JButton btnReports = UIHelper.button("View Reports", UIHelper.DARK_BLUE);

    btnRefresh.addActionListener(e -> loadIncidents());
    btnReports.addActionListener(e -> viewReports());

    btns.add(btnRefresh);
    btns.add(btnReports);

    p.add(new JScrollPane(incidentTable), BorderLayout.CENTER);
    p.add(btns,                           BorderLayout.SOUTH);
    return p;
}

    private void loadIncidents() {
    try {
        List<com.serds.model.Incident> list = DBHelper.getAllIncidents();
        DefaultTableModel m = (DefaultTableModel) incidentTable.getModel();
        m.setRowCount(0);
        for (com.serds.model.Incident inc : list) {
            List<String[]> reports = DBHelper.getReportsForIncident(inc.getIncidentId());
            m.addRow(new Object[]{
                inc.getIncidentId(),
                inc.getIncidentType(),
                inc.getAlertType(),
                inc.getPriorityLevel(),
                inc.getStatus(),
                inc.getSubCity(),
                inc.getCreatedAt() != null ? inc.getCreatedAt().toString() : "",
                reports.isEmpty() ? "None" : reports.size() + " report(s)"
            });
        }
        incidents = list;
    } catch (SERDSException e) { UIHelper.error(this, e.getMessage()); }
}
    private void viewReports() {
    int row = UIHelper.selectedRow(incidentTable);
    if (row < 0 || row >= incidents.size()) {
        UIHelper.info(this, "Select an incident first.");
        return;
    }
    String incidentId = incidents.get(row).getIncidentId();
    try {
        List<String[]> reports = DBHelper.getReportsForIncident(incidentId);
        if (reports.isEmpty()) {
            UIHelper.info(this, "No reports submitted for: " + incidentId);
            return;
        }
        // Build report text
        StringBuilder sb = new StringBuilder();
        for (String[] r : reports) {
            sb.append("Time      : ").append(r[0]).append("\n");
            sb.append("Responder : ").append(r[1]).append("\n");
            sb.append("Report    :\n").append(r[2]).append("\n");
            sb.append("─".repeat(40)).append("\n\n");
        }
        // Show in popup
        JTextArea txt = new JTextArea(sb.toString(), 15, 50);
        txt.setEditable(false);
        txt.setLineWrap(true);
        txt.setWrapStyleWord(true);
        txt.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JOptionPane.showMessageDialog(this,
                new JScrollPane(txt),
                "Reports for " + incidentId,
                JOptionPane.PLAIN_MESSAGE);
    } catch (SERDSException e) {
        UIHelper.error(this, e.getMessage());
    }
}

    // log tab 

    private JPanel logTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel lbl = new JLabel("incident_log.txt — written by IncidentLogger (file streams)");
        lbl.setFont(new Font("Arial", Font.ITALIC, 11));
        lbl.setForeground(Color.GRAY);
        txtLog.setEditable(false);
        txtLog.setFont(new Font("Monospaced", Font.PLAIN, 11));

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnRefresh = UIHelper.button("Reload",     UIHelper.TEAL);
        JButton btnExport  = UIHelper.button("Export CSV", UIHelper.DARK_BLUE);
        btnRefresh.addActionListener(e -> loadLog());
        btnExport.addActionListener(e  -> exportLog());
        btns.add(btnRefresh); btns.add(btnExport);

        p.add(lbl,                    BorderLayout.NORTH);
        p.add(new JScrollPane(txtLog),BorderLayout.CENTER);
        p.add(btns,                   BorderLayout.SOUTH);
        return p;
    }

    private void loadLog() {
        List<String> lines = IncidentLogger.readLog();
        txtLog.setText(lines.isEmpty()
                ? "(Log file is empty — create some incidents first.)"
                : String.join("\n", lines));
    }

    private void exportLog() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("incident_report.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                IncidentLogger.exportToCSV(chooser.getSelectedFile().getAbsolutePath());
                UIHelper.info(this, "Exported to: " + chooser.getSelectedFile().getName());
            } catch (Exception e) { UIHelper.error(this, "Export failed: " + e.getMessage()); }
        }
    }

    // audit log tab 

    private JPanel auditTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel lbl = new JLabel("Audit log — who did what and when");
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        JButton btnRef = UIHelper.button("Refresh", UIHelper.TEAL);
        btnRef.addActionListener(e -> loadAudit());
        p.add(lbl,                          BorderLayout.NORTH);
        p.add(new JScrollPane(auditTable),  BorderLayout.CENTER);
        p.add(btnRef,                       BorderLayout.SOUTH);
        return p;
    }

    private void loadAudit() {
        try {
            List<String[]> entries = DBHelper.getAuditLog();
            DefaultTableModel m = (DefaultTableModel) auditTable.getModel();
            m.setRowCount(0);
            for (String[] r : entries)
                m.addRow(new Object[]{ r[1], r[2], r[3], r[4], r[0] });
        } catch (SERDSException e) { UIHelper.error(this, e.getMessage()); }
    }
}
