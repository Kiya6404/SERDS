package com.serds.ui;

import com.serds.db.DBHelper;
import com.serds.model.*;
import com.serds.util.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;

public class CallOperatorFrame extends javax.swing.JFrame {

    private final CallOperator currentUser;

    public CallOperatorFrame(CallOperator currentUser) {
    this.currentUser = currentUser;
    initComponents();
    setLocationRelativeTo(null);

    // Add header bar at the top
    getContentPane().setLayout(new java.awt.BorderLayout());
    getContentPane().add(
        UIHelper.headerBar(currentUser.getDashboardTitle(),
                           currentUser.getFullName(), this),
        java.awt.BorderLayout.NORTH
    );
    getContentPane().add(new javax.swing.JScrollPane(jPanel1),
        java.awt.BorderLayout.CENTER
    );

    txtAddress.addFocusListener(new FocusAdapter() {
            @Override public void focusLost(FocusEvent e) {
                if (!txtAddress.getText().trim().isEmpty()) doGeocode();
            }
        });
        // Fill sub-city coords when sub-city changes
        cmbSubCity.addActionListener(e -> fillSubCityCoords());
        jButton1.setVisible(false);//was an accident , coudnt find the btn 
    }

    
    public JPanel buildForm() {
        return jPanel1;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtPhone = new javax.swing.JTextField();
        txtCallerName = new javax.swing.JTextField();
        cmbSex = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        cmbIncidentType = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        cmbPriority = new javax.swing.JComboBox<>();
        jButton1 = new javax.swing.JButton();
        btnLookup = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtAddress = new javax.swing.JTextArea();
        btnGeoLocation = new javax.swing.JButton();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        cmbSubCity = new javax.swing.JComboBox<>();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        txtLatitude = new javax.swing.JTextField();
        txtLongitude = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtDescription = new javax.swing.JTextArea();
        btnSubmit = new javax.swing.JButton();
        lblGeoStatus = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Adwaita Sans", 1, 15)); // NOI18N
        jLabel1.setText("Emergency Call  - Incident Form ");

        jLabel2.setText("Reporting phone:");

        jLabel3.setText("Reporting Party:");

        jLabel4.setText("Sex:");

        cmbSex.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Male ", "Female" }));

        jLabel5.setText("Incident Type:");

        cmbIncidentType.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "MEDICAL", "FIRE", "ACCIDENT ", "FLOOD", "CRIME", "EARTHQUAKE", "OTHERS" }));

        jLabel6.setText("Priority:");

        cmbPriority.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "CRITICAL", "HIGH", "MEDIUM", "LOW" }));

        jButton1.setText("jButton1");

        btnLookup.setBackground(new java.awt.Color(0, 102, 102));
        btnLookup.setText("Lookup");
        btnLookup.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        btnLookup.addActionListener(this::btnLookupActionPerformed);

        jLabel7.setText("Address:");

        txtAddress.setColumns(20);
        txtAddress.setRows(5);
        txtAddress.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jScrollPane1.setViewportView(txtAddress);

        btnGeoLocation.setBackground(new java.awt.Color(0, 102, 0));
        btnGeoLocation.setText("GeoLocation");
        btnGeoLocation.addActionListener(this::btnGeoLocationActionPerformed);

        jLabel9.setText("sub-City:");

        cmbSubCity.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Addis Ketema ", "Akaki Kality", "Arada", "Bole", "Gulele", "Kirkos", "Kolfe keranyo", "Lideta", "Nifas Silk_Lafto ", "Yeka ", "Lemi-Kura" }));

        jLabel10.setText("Latitude:");

        jLabel11.setText("Longitude:");

        txtLatitude.setText("0.0");

        txtLongitude.setText("0.0");

        jLabel12.setText("Description:");

        txtDescription.setColumns(20);
        txtDescription.setRows(5);
        txtDescription.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jScrollPane2.setViewportView(txtDescription);

        btnSubmit.setBackground(new java.awt.Color(204, 0, 51));
        btnSubmit.setText("Submit");
        btnSubmit.addActionListener(this::btnSubmitActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(56, 56, 56)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 242, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jLabel8)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(45, 45, 45)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel12)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 478, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7)
                            .addComponent(jLabel9)
                            .addComponent(jLabel11)
                            .addComponent(jLabel10))
                        .addGap(6, 6, 6)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtCallerName)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(cmbIncidentType, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(cmbPriority, javax.swing.GroupLayout.PREFERRED_SIZE, 194, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(0, 0, Short.MAX_VALUE))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(txtPhone, javax.swing.GroupLayout.PREFERRED_SIZE, 282, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnLookup, javax.swing.GroupLayout.DEFAULT_SIZE, 89, Short.MAX_VALUE)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel4)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(cmbSex, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jButton1)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 303, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(btnGeoLocation)
                                    .addComponent(lblGeoStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addContainerGap())
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(cmbSubCity, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addComponent(txtLongitude, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 111, Short.MAX_VALUE)
                                        .addComponent(txtLatitude, javax.swing.GroupLayout.Alignment.LEADING)))
                                .addGap(0, 0, Short.MAX_VALUE))))))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(310, Short.MAX_VALUE)
                .addComponent(btnSubmit)
                .addGap(302, 302, 302))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(51, 51, 51)
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtPhone, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(btnLookup)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtCallerName, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(cmbSex, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cmbIncidentType, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(cmbPriority, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel7)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(12, 12, 12)
                                .addComponent(btnGeoLocation)))
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(20, 20, 20)
                                .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 35, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(lblGeoStatus)))))
                .addGap(1, 1, 1)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 27, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbSubCity, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(txtLatitude, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(txtLongitude, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(29, 29, 29)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(39, 39, 39)
                .addComponent(btnSubmit)
                .addContainerGap(71, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(24, 24, 24))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLookupActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLookupActionPerformed
        doLookup();
    }//GEN-LAST:event_btnLookupActionPerformed

    private void btnGeoLocationActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGeoLocationActionPerformed
        doGeocode();
    }//GEN-LAST:event_btnGeoLocationActionPerformed

    private void btnSubmitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSubmitActionPerformed
        doSubmit();
    }//GEN-LAST:event_btnSubmitActionPerformed

    //logic

    private void doLookup() {
        String phone = txtPhone.getText().trim();
        if (phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a phone number first.");
            return;
        }
        try {
            String[] c = DBHelper.lookupCitizenByPhone(phone);
            // c = [fullName, sex, phone, address, subCity, emergencyContact]
            showCitizenPopup(c);
        } catch (SERDSException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Not Found",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showCitizenPopup(String[] c) {
        JPanel info = new JPanel(new GridLayout(6, 2, 6, 4));
        info.add(new JLabel("Full Name:"));         info.add(new JLabel(c[0]));
        info.add(new JLabel("Sex:"));               info.add(new JLabel(c[1]));
        info.add(new JLabel("Phone:"));             info.add(new JLabel(c[2]));
        info.add(new JLabel("Address:"));           info.add(new JLabel(c[3]));
        info.add(new JLabel("Sub-city:"));          info.add(new JLabel(c[4]));
        info.add(new JLabel("Emergency Contact:")); info.add(new JLabel(c[5] != null ? c[5] : "—"));

        JCheckBox chkUseAddress = new JCheckBox("Use profile address");

        JPanel popup = new JPanel(new BorderLayout(8, 8));
        popup.add(info,          BorderLayout.CENTER);
        popup.add(chkUseAddress, BorderLayout.SOUTH);

        int result = JOptionPane.showConfirmDialog(this, popup,
                "Citizen Profile Found", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            txtCallerName.setText(c[0]);
            setCombo(cmbSex, c[1]);
            if (chkUseAddress.isSelected()) {
                txtAddress.setText(c[3]);
                setCombo(cmbSubCity, c[4]);
                fillSubCityCoords();
            }
        }
    }

    private void doGeocode() {
        String addr = txtAddress.getText().trim();
        if (addr.isEmpty()) return;
        lblGeoStatus.setText("Geocoding...");
        lblGeoStatus.setForeground(Color.GRAY);
        new SwingWorker<double[], Void>() {
            @Override protected double[] doInBackground() {
                return GeocoderUtil.geocode(addr);
            }
            @Override protected void done() {
                try {
                    double[] coords = get();
                    if (coords != null) {
                        txtLatitude.setText(String.format("%.6f", coords[0]));
                        txtLongitude.setText(String.format("%.6f", coords[1]));
                        lblGeoStatus.setText("✓ Location found");
                        lblGeoStatus.setForeground(new Color(0, 140, 0));
                    } else {
                        fillSubCityCoords();
                        lblGeoStatus.setText("⚠ Using sub-city centre");
                        lblGeoStatus.setForeground(new Color(180, 100, 0));
                    }
                } catch (Exception ex) {
                    fillSubCityCoords();
                    lblGeoStatus.setText("⚠ Using sub-city centre");
                    lblGeoStatus.setForeground(new Color(180, 100, 0));
                }
            }
        }.execute();
    }

    private void fillSubCityCoords() {
        String subCity = (String) cmbSubCity.getSelectedItem();
        double[] centre = GeocoderUtil.subCityCentre(subCity);
        if (centre != null) {
            txtLatitude.setText(String.format("%.6f", centre[0]));
            txtLongitude.setText(String.format("%.6f", centre[1]));
        }
    }

    private void doSubmit() {
        String phone = txtPhone.getText().trim();
        String name  = txtCallerName.getText().trim();
        String addr  = txtAddress.getText().trim();

        if (phone.isEmpty() || addr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Phone and address are required.",
                    "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Ensure we have coordinates
        double lat = parseDouble(txtLatitude.getText());
        double lng = parseDouble(txtLongitude.getText());
        if (lat == 0.0 && lng == 0.0) {
            fillSubCityCoords();
            lat = parseDouble(txtLatitude.getText());
            lng = parseDouble(txtLongitude.getText());
        }

        // Incident constructor: id, type, alertType, priority, status,
        //   reporterName, reporterSex, reporterPhone, address, subCity, lat, lng, desc, createdAt
        Incident inc = new Incident(
                DBHelper.newId("INC"),
                (String) cmbIncidentType.getSelectedItem(),
                "CALL",
                (String) cmbPriority.getSelectedItem(),
                "REPORTED",
                name,
                (String) cmbSex.getSelectedItem(),
                phone,
                addr,
                (String) cmbSubCity.getSelectedItem(),
                lat,
                lng,
                txtDescription.getText().trim(),
                LocalDateTime.now()
        );

        try {
            DBHelper.saveIncident(inc, currentUser.getUserId());
            IncidentLogger.logToFile(inc);
            IncidentLogger.serialize(inc);
            DBHelper.writeAudit(currentUser.getUsername(), "CREATE_INCIDENT",
                    inc.getIncidentId(), inc.getIncidentType());
            JOptionPane.showMessageDialog(this, "Incident created: " + inc.getIncidentId());
            clearForm();
        } catch (SERDSException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        txtPhone.setText("");
        txtCallerName.setText("");
        txtAddress.setText("");
        txtDescription.setText("");
        txtLatitude.setText("0.0");
        txtLongitude.setText("0.0");
        lblGeoStatus.setText(" ");
    }

    private void setCombo(JComboBox<String> cmb, String value) {
        if (value == null) return;
        for (int i = 0; i < cmb.getItemCount(); i++) {
            if (cmb.getItemAt(i).trim().equalsIgnoreCase(value.trim())) {
                cmb.setSelectedIndex(i);
                return;
            }
        }
    }

    private double parseDouble(String s) {
        try { return Double.parseDouble(s.trim()); } catch (Exception e) { return 0.0; }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnGeoLocation;
    private javax.swing.JButton btnLookup;
    private javax.swing.JButton btnSubmit;
    private javax.swing.JComboBox<String> cmbIncidentType;
    private javax.swing.JComboBox<String> cmbPriority;
    private javax.swing.JComboBox<String> cmbSex;
    private javax.swing.JComboBox<String> cmbSubCity;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblGeoStatus;
    private javax.swing.JTextArea txtAddress;
    private javax.swing.JTextField txtCallerName;
    private javax.swing.JTextArea txtDescription;
    private javax.swing.JTextField txtLatitude;
    private javax.swing.JTextField txtLongitude;
    private javax.swing.JTextField txtPhone;
    // End of variables declaration//GEN-END:variables
}
