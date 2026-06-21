package com.serds.ui;

import com.serds.db.DBHelper;
import com.serds.model.Responder;
import com.serds.util.SERDSException;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class ResponderFrame extends JFrame {

    private final Responder currentUser;
    private JTable assignTable   = UIHelper.table("Dispatch ID","Incident","Type","Priority","Location","Status");
    private JTable resourceTable = UIHelper.table("ID","Resource","Quantity");
    private JTextArea txtReport  = new JTextArea(6, 30);
    private List<String[]> assignments = new ArrayList<>();
    private List<String[]> resources   = new ArrayList<>();

    public ResponderFrame(Responder user) {
        this.currentUser = user;
        setTitle("AAECC — " + user.getDashboardTitle());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(UIHelper.headerBar(user.getDashboardTitle(), user.getFullName(), this), BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("My Assignments", assignmentsTab());
        tabs.addTab("Submit Report",  reportTab());
        tabs.addTab("My Resources",   resourcesTab());
        add(tabs, BorderLayout.CENTER);
        loadAssignments();
        loadResources();
        setVisible(true);
    }

    private JPanel assignmentsTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel lbl = new JLabel("Unit: " + currentUser.getUnitName() + "  |  Agency: " + currentUser.getAgencyType());
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnRef    = UIHelper.button("Refresh",  UIHelper.TEAL);
        JButton btnAccept = UIHelper.button("Accept",   new Color(0, 140, 0));
        JButton btnRoute  = UIHelper.button("En Route", UIHelper.ORANGE);
        JButton btnScene  = UIHelper.button("On Scene", UIHelper.DARK_BLUE);
        JButton btnResolve= UIHelper.button("Resolved", Color.DARK_GRAY);
        btnRef.addActionListener(e    -> loadAssignments());
        btnAccept.addActionListener(e -> updateStatus("ACKNOWLEDGED", "DISPATCHED"));
        btnRoute.addActionListener(e  -> updateStatus("EN_ROUTE",     "EN_ROUTE"));
        btnScene.addActionListener(e  -> updateStatus("ON_SCENE",     "ON_SCENE"));
        btnResolve.addActionListener(e-> updateStatus("RESOLVED",     "RESOLVED"));
        btns.add(btnRef); btns.add(btnAccept); btns.add(btnRoute); btns.add(btnScene); btns.add(btnResolve);
        p.add(lbl,                          BorderLayout.NORTH);
        p.add(new JScrollPane(assignTable), BorderLayout.CENTER);
        p.add(btns,                         BorderLayout.SOUTH);
        return p;
    }

    private void loadAssignments() {
        try {
            assignments = DBHelper.getDispatchesForUnit(currentUser.getUnitId());
            DefaultTableModel m = (DefaultTableModel) assignTable.getModel();
            m.setRowCount(0);
            for (String[] r : assignments)
                m.addRow(new Object[]{ r[0], r[1], r[2], r[3], r[4], r[5] });
        } catch (SERDSException e) { UIHelper.error(this, e.getMessage()); }
    }

    private void updateStatus(String dispStatus, String incStatus) {
        int row = UIHelper.selectedRow(assignTable);
        if (row < 0) { UIHelper.info(this, "Select an assignment first."); return; }
        String dId = assignments.get(row)[0];
        String iId = assignments.get(row)[1];
        try {
            DBHelper.updateDispatchStatus(dId, dispStatus);
            DBHelper.updateIncidentStatus(iId, incStatus);
            if ("RESOLVED".equals(dispStatus))
                DBHelper.updateUnitStatus(currentUser.getUnitId(), "AVAILABLE");
            DBHelper.writeAudit(currentUser.getUsername(), "STATUS_" + dispStatus, "dispatch:" + dId, "");
            UIHelper.info(this, "Status: " + dispStatus);
            loadAssignments();
        } catch (SERDSException e) { UIHelper.error(this, e.getMessage()); }
    }

    private JPanel reportTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel lbl = new JLabel("Select an assignment, then write your field report:");
        lbl.setFont(new Font("Arial", Font.ITALIC, 12));
        JButton btn = UIHelper.button("Submit Report", UIHelper.RED);
        btn.addActionListener(e -> {
            int row = UIHelper.selectedRow(assignTable);
            if (row < 0) { UIHelper.info(this, "Select an assignment from My Assignments first."); return; }
            String iId = assignments.get(row)[1];
            String content = txtReport.getText().trim();
            if (content.isEmpty()) { UIHelper.error(this, "Report cannot be empty."); return; }
            try {
                DBHelper.saveReport(iId, currentUser.getUserId(), content);
                UIHelper.info(this, "Report submitted for " + iId);
                txtReport.setText("");
            } catch (SERDSException ex) { UIHelper.error(this, ex.getMessage()); }
        });
        p.add(lbl,                        BorderLayout.NORTH);
        p.add(new JScrollPane(txtReport), BorderLayout.CENTER);
        p.add(btn,                        BorderLayout.SOUTH);
        return p;
    }

    private JPanel resourcesTab() {
        JPanel p = new JPanel(new BorderLayout(8, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel lbl = new JLabel("Your unit's resources — add or remove items:");
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JTextField txtType = new JTextField(16);
        JTextField txtQty  = new JTextField("1", 4);
        JButton btnAdd = UIHelper.button("Add",     new Color(0, 140, 0));
        JButton btnDel = UIHelper.button("Delete",  UIHelper.RED);
        JButton btnRef = UIHelper.button("Refresh", UIHelper.TEAL);
        addRow.add(new JLabel("Resource:")); addRow.add(txtType);
        addRow.add(new JLabel("Quantity:")); addRow.add(txtQty);
        addRow.add(btnAdd); addRow.add(btnDel); addRow.add(btnRef);

        btnAdd.addActionListener(e -> {
            String type = txtType.getText().trim();
            if (type.isEmpty()) { UIHelper.error(this, "Enter resource type."); return; }
            try {
                int qty = Integer.parseInt(txtQty.getText().trim());
                DBHelper.addResource(currentUser.getUnitId(), type, qty);
                txtType.setText(""); txtQty.setText("1");
                loadResources();
            } catch (NumberFormatException ex) { UIHelper.error(this, "Quantity must be a number."); }
              catch (SERDSException ex)        { UIHelper.error(this, ex.getMessage()); }
        });

        btnDel.addActionListener(e -> {
            int row = UIHelper.selectedRow(resourceTable);
            if (row < 0) { UIHelper.info(this, "Select a resource to delete."); return; }
            try {
                DBHelper.deleteResource(resources.get(row)[0]);
                loadResources();
            } catch (SERDSException ex) { UIHelper.error(this, ex.getMessage()); }
        });

        btnRef.addActionListener(e -> loadResources());

        JPanel top = new JPanel(new BorderLayout());
        top.add(lbl,    BorderLayout.NORTH);
        top.add(addRow, BorderLayout.CENTER);
        p.add(top,                             BorderLayout.NORTH);
        p.add(new JScrollPane(resourceTable), BorderLayout.CENTER);
        return p;
    }

    private void loadResources() {
        try {
            resources = DBHelper.getResources(currentUser.getUnitId());
            DefaultTableModel m = (DefaultTableModel) resourceTable.getModel();
            m.setRowCount(0);
            for (String[] r : resources)
                m.addRow(new Object[]{ r[0], r[1], r[2] });
        } catch (SERDSException e) { UIHelper.error(this, e.getMessage()); }
    }
}
