package com.serds.ui;

import com.serds.db.DBHelper;
import com.serds.model.*;
import com.serds.util.DispatchAdvisor;
import com.serds.util.SERDSException;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Embeddable dispatcher panel — used inside CoordinatorFrame's tabs.
 * Same logic as DispatcherFrame but as a JPanel.
 */
public class DispatcherPanel extends JPanel {

    private final String username;
    private final String userId;
    private final Timer  autoRefresh;

    private JTable incidentTable = UIHelper.table("ID","Alert","Type","Priority","Status","Sub-city","Time");
    private JTable unitTable     = UIHelper.table("Unit Name","Agency","Status","Sub-city");
    private JTable hospitalTable = UIHelper.table("Hospital","Sub-city","Beds","Phone");
    private JTextArea txtDetails  = new JTextArea(6, 28);
    private JTextArea txtSuggest  = new JTextArea(5, 28);
    private JLabel   lblRefresh   = new JLabel(" ");

    private List<Incident>      incidents = new ArrayList<>();
    private List<ResponderUnit> units     = new ArrayList<>();
    private List<Hospital>      hospitals = new ArrayList<>();

    public DispatcherPanel(String username, String userId) {
        super(new BorderLayout(6, 6));
        this.username = username;
        this.userId   = userId;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        txtDetails.setEditable(false);
        txtDetails.setLineWrap(true);
        txtSuggest.setEditable(false);
        txtSuggest.setFont(new Font("Monospaced", Font.PLAIN, 11));
        buildUI();
        incidentTable.getSelectionModel().addListSelectionListener(
                e -> { if (!e.getValueIsAdjusting()) showDetails(); });
        autoRefresh = new Timer(60_000, e -> refresh());
        autoRefresh.start();
        refresh();
    }

    private void buildUI() {
        incidentTable.setDefaultRenderer(Object.class, new IncidentRowRenderer());

        JPanel incP = titled("Active Incidents (SILENT=red | CRITICAL=orange)", new JScrollPane(incidentTable));
        JPanel detP = titled("Incident Details",          new JScrollPane(txtDetails));
        JPanel sugP = titled("Smart Dispatch Suggestions",new JScrollPane(txtSuggest));
        JPanel midP = split(detP, sugP);
        JPanel uniP = titled("Responder Units",           new JScrollPane(unitTable));
        JPanel hosP = titled("Hospitals (from HMS)",      new JScrollPane(hospitalTable));
        JPanel botP = split(uniP, hosP);

        JPanel grid = new JPanel(new GridLayout(3, 1, 6, 6));
        grid.add(incP); grid.add(midP); grid.add(botP);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton btnRef  = UIHelper.button("Refresh",         UIHelper.TEAL);
        JButton btnDisp = UIHelper.button("Dispatch Unit",   UIHelper.RED);
        JButton btnHosp = UIHelper.button("Notify Hospital", UIHelper.ORANGE);
        JButton btnClose= UIHelper.button("Close Incident",  Color.DARK_GRAY);
        btnRef.addActionListener(e   -> refresh());
        btnDisp.addActionListener(e  -> dispatchUnit());
        btnHosp.addActionListener(e  -> notifyHospital());
        btnClose.addActionListener(e -> closeIncident());
        btns.add(btnRef); btns.add(btnDisp); btns.add(btnHosp); btns.add(btnClose);

        lblRefresh.setFont(new Font("Arial", Font.ITALIC, 10));
        lblRefresh.setForeground(Color.GRAY);
        JPanel south = new JPanel(new BorderLayout());
        south.add(btns, BorderLayout.WEST);
        south.add(lblRefresh, BorderLayout.EAST);

        add(grid,  BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    public void refresh() {
        try {
            incidents = DBHelper.getActiveIncidents();
            units     = DBHelper.getAllUnits();
            hospitals = DBHelper.getHospitals();
            fill(incidentTable); fillUnits(); fillHospitals();
            lblRefresh.setText("Refreshed: " +
                    java.time.LocalTime.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS));
        } catch (SERDSException e) { UIHelper.error(this, e.getMessage()); }
    }

    private void fill(JTable t) {
        DefaultTableModel m = (DefaultTableModel) t.getModel();
        m.setRowCount(0);
        for (Incident i : incidents)
            m.addRow(new Object[]{i.getIncidentId(), i.getAlertType(), i.getIncidentType(),
                i.getPriorityLevel(), i.getStatus(), i.getSubCity(),
                i.getCreatedAt() != null
                    ? i.getCreatedAt().toLocalTime().truncatedTo(java.time.temporal.ChronoUnit.SECONDS)
                    : ""});
    }

    private void fillUnits() {
        DefaultTableModel m = (DefaultTableModel) unitTable.getModel();
        m.setRowCount(0);
        for (ResponderUnit u : units)
            m.addRow(new Object[]{u.getUnitName(), u.getAgencyType(), u.getStatus(), u.getSubCity()});
    }

    private void fillHospitals() {
        DefaultTableModel m = (DefaultTableModel) hospitalTable.getModel();
        m.setRowCount(0);
        for (Hospital h : hospitals)
            m.addRow(new Object[]{h.getName(), h.getSubCity(), h.getAvailableBeds(), h.getPhone()});
    }

    private void showDetails() {
        Incident inc = selectedIncident();
        if (inc == null) { txtDetails.setText("Select an incident."); txtSuggest.setText(""); return; }
        txtDetails.setText(
            "ID       : " + inc.getIncidentId()   + "\nType     : " + inc.getIncidentType() +
            "\nPriority : " + inc.getPriorityLevel() + "\nStatus   : " + inc.getStatus() +
            "\nReporter : " + inc.getReporterName() + "  " + inc.getReporterPhone() +
            "\nLocation : " + inc.getAddress() + ", " + inc.getSubCity() +
            "\nCoords   : " + String.format("%.5f, %.5f", inc.getLatitude(), inc.getLongitude()) +
            "\nHospital : " + (inc.needsHospital() ? "Required" : "Not required") +
            "\n\n" + inc.getDescription());
        List<DispatchAdvisor.Suggestion> sug = DispatchAdvisor.suggest(inc, units);
        StringBuilder sb = new StringBuilder();
        sb.append("Needed: ").append(String.join(", ", DispatchAdvisor.neededAgencies(inc))).append("\n\n");
        int r = 1;
        for (DispatchAdvisor.Suggestion s : sug) {
            sb.append(r++).append(". ");
            if (s.agencyMatch) sb.append("★ ");
            sb.append(s.unit.getUnitName()).append("  [").append(s.unit.getAgencyType()).append("]")
              .append("\n   ").append(String.format("%.2f km", s.distanceKm))
              .append("  score:").append(s.score).append("\n");
            if (r > 6) break;
        }
        if (sug.isEmpty()) sb.append("No available units.");
        txtSuggest.setText(sb.toString());
    }

    private void dispatchUnit() {
        Incident inc = selectedIncident();
        if (inc == null) { UIHelper.info(this, "Select an incident first."); return; }
        int uRow = UIHelper.selectedRow(unitTable);
        if (uRow < 0) { UIHelper.info(this, "Select a unit."); return; }
        ResponderUnit u = units.get(uRow);
        if (!"AVAILABLE".equals(u.getStatus())) { UIHelper.error(this, u.getUnitName() + " not available."); return; }
        String notes = JOptionPane.showInputDialog(this, "Dispatch notes:");
        if (notes == null) return;
        try {
            DBHelper.dispatchUnit(inc.getIncidentId(), u.getUnitId(), userId, notes);
            DBHelper.writeAudit(username, "DISPATCH_UNIT", u.getUnitId(), "incident:" + inc.getIncidentId());
            UIHelper.info(this, "Dispatched: " + u.getUnitName());
            refresh();
        } catch (SERDSException e) { UIHelper.error(this, e.getMessage()); }
    }

    private void notifyHospital() {
        Incident inc = selectedIncident();
        if (inc == null) { UIHelper.info(this, "Select an incident first."); return; }
        int hRow = UIHelper.selectedRow(hospitalTable);
        if (hRow < 0) { UIHelper.info(this, "Select a hospital."); return; }
        Hospital h = hospitals.get(hRow);
        if (h.getAvailableBeds() == 0) { UIHelper.error(this, "No beds at " + h.getName()); return; }
        try {
            DBHelper.notifyHospital(inc.getIncidentId(), h.getHospitalId(), userId);
            UIHelper.info(this, "Notified: " + h.getName());
            refresh();
        } catch (SERDSException e) { UIHelper.error(this, e.getMessage()); }
    }

    private void closeIncident() {
        Incident inc = selectedIncident();
        if (inc == null) { UIHelper.info(this, "Select an incident first."); return; }
        if (JOptionPane.showConfirmDialog(this, "Close " + inc.getIncidentId() + "?",
                "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            DBHelper.updateIncidentStatus(inc.getIncidentId(), "CLOSED");
            UIHelper.info(this, "Closed.");
            refresh();
        } catch (SERDSException e) { UIHelper.error(this, e.getMessage()); }
    }

    private Incident selectedIncident() {
        int r = UIHelper.selectedRow(incidentTable);
        return (r < 0 || r >= incidents.size()) ? null : incidents.get(r);
    }

    private JPanel titled(String t, Component c) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(t));
        p.add(c); return p;
    }

    private JPanel split(Component l, Component r) {
        JPanel p = new JPanel(new GridLayout(1, 2, 8, 0));
        p.add(l); p.add(r); return p;
    }

    private class IncidentRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v,
                boolean sel, boolean foc, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            if (!sel && row < incidents.size()) {
                Incident inc = incidents.get(t.convertRowIndexToModel(row));
                if ("SILENT".equals(inc.getAlertType()))       c.setBackground(new Color(255, 200, 200));
                else if ("CRITICAL".equals(inc.getPriorityLevel())) c.setBackground(new Color(255, 235, 190));
                else c.setBackground(Color.WHITE);
            }
            return c;
        }
    }
}
