package com.serds.ui;

import com.serds.db.DBHelper;
import com.serds.model.*;
import com.serds.util.DispatchAdvisor;
import com.serds.util.SERDSException;
import java.awt.*;
import java.util.List;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;

public class DispatcherFrame extends JFrame {

    protected final Dispatcher currentUser;
    protected final Timer      autoRefresh;

    protected JTable incidentTable = UIHelper.table("ID","Alert","Type","Priority","Status","Sub-city","Time");
    protected JTable unitTable     = UIHelper.table("Unit Name","Agency","Status","Sub-city");
    protected JTable hospitalTable = UIHelper.table("Hospital","Sub-city","Beds","Phone");

    protected JTextArea txtDetails  = new JTextArea(7, 30);
    protected JTextArea txtSuggest  = new JTextArea(6, 30);
    protected JLabel    lblRefresh  = new JLabel(" ");

    protected List<Incident>      incidents = new ArrayList<>();
    protected List<ResponderUnit> units     = new ArrayList<>();
    protected List<Hospital>      hospitals = new ArrayList<>();

    public DispatcherFrame(Dispatcher user) {
        this.currentUser = user;
        setTitle("AAECC — " + user.getDashboardTitle());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        buildUI();
        incidentTable.getSelectionModel().addListSelectionListener(
                e -> { if (!e.getValueIsAdjusting()) showDetails(); });
        autoRefresh = new Timer(60_000, e -> refresh());
        autoRefresh.start();
        refresh();
        setVisible(true);
    }

    protected void buildUI() {
        setLayout(new BorderLayout(6, 6));
        add(UIHelper.headerBar(currentUser.getDashboardTitle(),
                currentUser.getFullName(), this), BorderLayout.NORTH);

        incidentTable.setDefaultRenderer(Object.class, new IncidentRowRenderer());
        txtDetails.setEditable(false);
        txtDetails.setLineWrap(true);
        txtSuggest.setEditable(false);
        txtSuggest.setFont(new Font("Monospaced", Font.PLAIN, 12));

        JPanel incPanel = titledPanel("Active Incidents  (SILENT=red | CRITICAL=orange)",
                new JScrollPane(incidentTable));
        JPanel detPanel = titledPanel("Incident Details", new JScrollPane(txtDetails));
        JPanel sugPanel = titledPanel("Smart Dispatch Suggestions", new JScrollPane(txtSuggest));
        JPanel midPanel = splitH(detPanel, sugPanel);
        JPanel unitPanel = titledPanel("Responder Units", new JScrollPane(unitTable));
        JPanel hospPanel = titledPanel("Hospitals (from HMS)", new JScrollPane(hospitalTable));
        JPanel botPanel  = splitH(unitPanel, hospPanel);

        JPanel centre = new JPanel(new GridLayout(3, 1, 6, 6));
        centre.setBorder(BorderFactory.createEmptyBorder(6, 8, 4, 8));
        centre.add(incPanel);
        centre.add(midPanel);
        centre.add(botPanel);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        JButton btnRefresh  = UIHelper.button("Refresh Now",    UIHelper.TEAL);
        JButton btnDispatch = UIHelper.button("Dispatch Unit",  UIHelper.RED);
        JButton btnHospital = UIHelper.button("Notify Hospital",UIHelper.ORANGE);
        JButton btnClose    = UIHelper.button("Close Incident", Color.DARK_GRAY);
        btnRefresh.addActionListener(e  -> refresh());
        btnDispatch.addActionListener(e -> dispatchUnit());
        btnHospital.addActionListener(e -> notifyHospital());
        btnClose.addActionListener(e    -> closeIncident());
        buttons.add(btnRefresh); buttons.add(btnDispatch);
        buttons.add(btnHospital); buttons.add(btnClose);

        lblRefresh.setFont(new Font("Arial", Font.ITALIC, 10));
        lblRefresh.setForeground(Color.GRAY);
        JPanel south = new JPanel(new BorderLayout());
        south.add(buttons, BorderLayout.WEST);
        south.add(lblRefresh, BorderLayout.EAST);

        add(centre, BorderLayout.CENTER);
        add(south,  BorderLayout.SOUTH);
    }

    public void refresh() {
        try {
            incidents = DBHelper.getActiveIncidents();
            units     = DBHelper.getAllUnits();
            hospitals = DBHelper.getHospitals();
            fillTable(incidentTable, incidents);
            fillUnitTable();
            fillHospTable();
            lblRefresh.setText("Refreshed: " +
                    java.time.LocalTime.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS));
        } catch (SERDSException e) { UIHelper.error(this, e.getMessage()); }
    }

    private void fillTable(JTable t, List<Incident> list) {
        DefaultTableModel m = (DefaultTableModel) t.getModel();
        m.setRowCount(0);
        for (Incident i : list) {
            m.addRow(new Object[]{ i.getIncidentId(), i.getAlertType(), i.getIncidentType(),
                i.getPriorityLevel(), i.getStatus(), i.getSubCity(),
                i.getCreatedAt() != null
                    ? i.getCreatedAt().toLocalTime().truncatedTo(java.time.temporal.ChronoUnit.SECONDS)
                    : "" });
        }
    }

    private void fillUnitTable() {
        DefaultTableModel m = (DefaultTableModel) unitTable.getModel();
        m.setRowCount(0);
        for (ResponderUnit u : units)
            m.addRow(new Object[]{ u.getUnitName(), u.getAgencyType(), u.getStatus(), u.getSubCity() });
    }

    private void fillHospTable() {
        DefaultTableModel m = (DefaultTableModel) hospitalTable.getModel();
        m.setRowCount(0);
        for (Hospital h : hospitals)
            m.addRow(new Object[]{ h.getName(), h.getSubCity(), h.getAvailableBeds(), h.getPhone() });
    }

    protected void showDetails() {
        Incident inc = selectedIncident();
        if (inc == null) { txtDetails.setText("Select an incident."); txtSuggest.setText(""); return; }

        txtDetails.setText(
            "ID       : " + inc.getIncidentId()   + "\n" +
            "Type     : " + inc.getIncidentType()  + "\n" +
            "Alert    : " + inc.getAlertType()     + "\n" +
            "Priority : " + inc.getPriorityLevel() + "\n" +
            "Status   : " + inc.getStatus()        + "\n" +
            "Reporter : " + inc.getReporterName()  + "  /  " + inc.getReporterPhone() + "\n" +
            "Location : " + inc.getAddress()       + ", " + inc.getSubCity() + "\n" +
            "Coords   : " + String.format("%.5f, %.5f", inc.getLatitude(), inc.getLongitude()) + "\n" +
            "Hospital : " + (inc.needsHospital() ? "Required" : "Not required") + "\n\n" +
            "Description: " + inc.getDescription());

        List<DispatchAdvisor.Suggestion> sug = DispatchAdvisor.suggest(inc, units);
        StringBuilder sb = new StringBuilder();
        sb.append("Needed: ").append(String.join(", ", DispatchAdvisor.neededAgencies(inc))).append("\n\n");
        int rank = 1;
        for (DispatchAdvisor.Suggestion s : sug) {
            sb.append(rank++).append(". ");
            if (s.agencyMatch) sb.append("★ ");
            sb.append(s.unit.getUnitName())
              .append("  [").append(s.unit.getAgencyType()).append("]")
              .append("\n   ").append(String.format("%.2f km", s.distanceKm))
              .append("  score:").append(s.score).append("\n");
            if (rank > 6) break;
        }
        if (sug.isEmpty()) sb.append("No available units.");
        txtSuggest.setText(sb.toString());
    }

    protected void dispatchUnit() {
        Incident inc = selectedIncident();
        if (inc == null) { UIHelper.info(this, "Select an incident first."); return; }
        int uRow = UIHelper.selectedRow(unitTable);
        if (uRow < 0) { UIHelper.info(this, "Select a unit from the table."); return; }
        ResponderUnit unit = units.get(uRow);
        if (!"AVAILABLE".equals(unit.getStatus())) {
            UIHelper.error(this, unit.getUnitName() + " is not available."); return;
        }
        String notes = JOptionPane.showInputDialog(this, "Dispatch notes (optional):");
        if (notes == null) return;
        try {
            DBHelper.dispatchUnit(inc.getIncidentId(), unit.getUnitId(),
                    currentUser.getUserId(), notes);
            DBHelper.writeAudit(currentUser.getUsername(), "DISPATCH_UNIT",
                    unit.getUnitId(), "incident:" + inc.getIncidentId());
            UIHelper.info(this, "Dispatched: " + unit.getUnitName());
            refresh();
        } catch (SERDSException e) { UIHelper.error(this, e.getMessage()); }
    }

    protected void notifyHospital() {
        Incident inc = selectedIncident();
        if (inc == null) { UIHelper.info(this, "Select an incident first."); return; }
        int hRow = UIHelper.selectedRow(hospitalTable);
        if (hRow < 0) { UIHelper.info(this, "Select a hospital."); return; }
        Hospital h = hospitals.get(hRow);
        if (h.getAvailableBeds() == 0) { UIHelper.error(this, "No beds available at " + h.getName()); return; }
        try {
            DBHelper.notifyHospital(inc.getIncidentId(), h.getHospitalId(), currentUser.getUserId());
            DBHelper.writeAudit(currentUser.getUsername(), "NOTIFY_HOSPITAL",
                    h.getHospitalId(), "incident:" + inc.getIncidentId());
            UIHelper.info(this, "Notified: " + h.getName());
            refresh();
        } catch (SERDSException e) { UIHelper.error(this, e.getMessage()); }
    }

    protected void closeIncident() {
        Incident inc = selectedIncident();
        if (inc == null) { UIHelper.info(this, "Select an incident first."); return; }
        if (JOptionPane.showConfirmDialog(this, "Close " + inc.getIncidentId() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            DBHelper.updateIncidentStatus(inc.getIncidentId(), "CLOSED");
            UIHelper.info(this, "Incident closed: " + inc.getIncidentId());
            refresh();
        } catch (SERDSException e) { UIHelper.error(this, e.getMessage()); }
    }

    protected Incident selectedIncident() {
        int r = UIHelper.selectedRow(incidentTable);
        return (r < 0 || r >= incidents.size()) ? null : incidents.get(r);
    }

    private JPanel titledPanel(String title, Component comp) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(comp);
        return p;
    }

    private JPanel splitH(Component left, Component right) {
        JPanel p = new JPanel(new GridLayout(1, 2, 8, 0));
        p.add(left); p.add(right);
        return p;
    }

    private class IncidentRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            if (!sel && row < incidents.size()) {
                Incident inc = incidents.get(t.convertRowIndexToModel(row));
                if ("SILENT".equals(inc.getAlertType()))
                    c.setBackground(new Color(255, 200, 200));
                else if ("CRITICAL".equals(inc.getPriorityLevel()))
                    c.setBackground(new Color(255, 235, 190));
                else
                    c.setBackground(Color.WHITE);
            }
            return c;
        }
    }
}
