package com.serds.ui;

import com.serds.db.DBHelper;
import com.serds.model.Incident;
import com.serds.util.GeocoderUtil;
import com.serds.util.IncidentLogger;
import com.serds.util.SERDSException;
import java.awt.*;
import java.time.LocalDateTime;
import javax.swing.*;

/**
 * Standalone citizen silent alert simulator.
 * No login required. Floats above all windows during demo.
 * Simulates a citizen pressing  USSD.
 */
public class CitizenSimulatorFrame extends JFrame {

    private JTextField        txtPhone   = new JTextField("0911000000", 14);
    private JComboBox<String> cmbType    = new JComboBox<>(new String[]{
            "MEDICAL","FIRE","ACCIDENT","FLOOD","CRIME","GAS_LEAK","OTHER"});
    private JComboBox<String> cmbSubCity = new JComboBox<>(GeocoderUtil.subCityNames());
    private JLabel            lblStatus  = new JLabel(" ", SwingConstants.CENTER);

    public CitizenSimulatorFrame() {
        setTitle("* Citizen Alert Simulator");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        setAlwaysOnTop(true);
        buildUI();
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("Silent Alert Simulator", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 16));
        JLabel sub = new JLabel("Simulates citizen pressing USSD on their phone",
                SwingConstants.CENTER);
        sub.setFont(new Font("Arial", Font.ITALIC, 11));
        sub.setForeground(Color.GRAY);
        JPanel header = new JPanel(new GridLayout(2, 1, 2, 2));
        header.add(title); header.add(sub);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6); c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx=0; c.gridy=0; form.add(new JLabel("Phone Number:"),   c);
        c.gridx=1;             form.add(txtPhone, c);
        c.gridx=0; c.gridy=1; form.add(new JLabel("Emergency Type:"), c);
        c.gridx=1;             form.add(cmbType, c);
        c.gridx=0; c.gridy=2; form.add(new JLabel("Sub-city:"),       c);
        c.gridx=1;             form.add(cmbSubCity, c);

        JButton btnSend = new JButton("SEND SILENT ALERT");
        btnSend.setBackground(new Color(200, 30, 30));
        btnSend.setForeground(Color.WHITE);
        btnSend.setFont(new Font("Arial", Font.BOLD, 15));
        btnSend.setPreferredSize(new Dimension(260, 46));
        btnSend.setOpaque(true);
        btnSend.setBorderPainted(false);
        btnSend.addActionListener(e -> sendAlert());

        lblStatus.setFont(new Font("Arial", Font.ITALIC, 11));

        JPanel south = new JPanel(new BorderLayout(4, 4));
        south.add(btnSend,   BorderLayout.CENTER);
        south.add(lblStatus, BorderLayout.SOUTH);

        main.add(header, BorderLayout.NORTH);
        main.add(form,   BorderLayout.CENTER);
        main.add(south,  BorderLayout.SOUTH);
        add(main);
    }

    private void sendAlert() {
        String phone   = txtPhone.getText().trim();
        String type    = (String) cmbType.getSelectedItem();
        String subCity = (String) cmbSubCity.getSelectedItem();

        if (phone.isEmpty()) {
            lblStatus.setText("Enter a phone number.");
            lblStatus.setForeground(Color.RED);
            return;
        }

        double[] coords = GeocoderUtil.subCityCentre(subCity);
        double lat = coords != null ? coords[0] : 9.0349;
        double lng = coords != null ? coords[1] : 38.7559;

        // Constructor: id, type, alertType, priority, status,
        //   reporterName, reporterSex, reporterPhone, address, subCity, lat, lng, desc, createdAt
        Incident alert = new Incident(
                DBHelper.newId("INC"),
                type,
                "SILENT",
                "HIGH",
                "REPORTED",
                "Unknown Caller",
                "Unknown",
                phone,
                subCity + " area",
                subCity,
                lat, lng,
                "Silent alert received via USSD simulation.",
                LocalDateTime.now()
        );

        try {
            // Use U-OP as system user for silent alerts
            DBHelper.saveIncident(alert, "U-OP");
            IncidentLogger.logToFile(alert);
            IncidentLogger.serialize(alert);
            lblStatus.setText("Alert sent: " + alert.getIncidentId());
            lblStatus.setForeground(new Color(0, 140, 0));
        } catch (SERDSException e) {
            lblStatus.setText("Failed: " + e.getMessage());
            lblStatus.setForeground(Color.RED);
        }
    }
}
