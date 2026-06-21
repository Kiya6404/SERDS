package com.serds.ui;

import com.serds.db.DBHelper;
import com.serds.model.*;
import com.serds.util.SERDSException;
import javax.swing.SwingWorker;
import javax.swing.JOptionPane;

public class LoginFrame extends javax.swing.JFrame {

    public LoginFrame() {
        initComponents();
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtUsername = new javax.swing.JTextField();
        txtPwd = new javax.swing.JPasswordField();
        btnLogin = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        cmbRole = new javax.swing.JComboBox<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel1.setFont(new java.awt.Font("Adwaita Sans", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(204, 0, 0));
        jLabel1.setText("AAECC");

        jLabel2.setFont(new java.awt.Font("Adwaita Sans", 1, 16)); // NOI18N
        jLabel2.setText("Addis Ababa Emergency Coordination Center  ");

        jLabel3.setText(" Smart Emergency Response and Dispatch System ");

        jLabel4.setText("Username:");

        jLabel5.setText("Password:");

        txtPwd.addActionListener(this::btnLoginActionPerformed);

        btnLogin.setBackground(new java.awt.Color(204, 0, 0));
        btnLogin.setForeground(java.awt.Color.WHITE);
        btnLogin.setText("Login");
        btnLogin.addActionListener(this::btnLoginActionPerformed);

        jLabel6.setText("Role:");

        cmbRole.setBackground(new java.awt.Color(153, 153, 255));
        cmbRole.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] {
            "Any Role", "Operator", "Coordinator", "Dispatcher", "Responder", "Admin"
        }));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(180, 180, 180)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(58, 58, 58)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 366, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel4)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGap(2, 2, 2)
                                        .addComponent(jLabel5))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGap(17, 17, 17)
                                        .addComponent(jLabel6)))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(cmbRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(txtUsername)
                                        .addComponent(txtPwd, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE))))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(204, 204, 204)
                        .addComponent(btnLogin)))
                .addContainerGap(67, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtUsername, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(21, 21, 21)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtPwd, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(23, 23, 23)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(cmbRole, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 45, Short.MAX_VALUE)
                .addComponent(btnLogin)
                .addGap(34, 34, 34))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLoginActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLoginActionPerformed
        doLogin();
    }//GEN-LAST:event_btnLoginActionPerformed

    // login logic 

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPwd.getPassword());
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter username and password.");
            return;
        }
        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        new SwingWorker<User, Void>() {
            @Override protected User doInBackground() throws Exception {
                return DBHelper.login(username, password);
            }
            @Override protected void done() {
                try {
                    User user = get();

                    // Role combo validation — only check if user picked a specific role
                    // "Any Role" means skip the check
                    String selected = ((String) cmbRole.getSelectedItem()).trim();
                    if (!selected.equals("Any Role")) {
                        String expectedRole = comboToRole(selected);
                        // Coordinator combo matches both CALL_OPERATOR+DISPATCHER users
                        boolean roleOk;
                        if (expectedRole.equals("COORDINATOR")) {
                            roleOk = user.getRole().equals("COORDINATOR");
                        } else {
                            roleOk = user.getRole().equals(expectedRole);
                        }
                        if (!roleOk) {
                            JOptionPane.showMessageDialog(LoginFrame.this,
                                "Selected role '" + selected + "' does not match this account.\n" +
                                "Actual role: " + user.getRole() + "\n" +
                                "Tip: select 'Any Role' to skip role check.");
                            btnLogin.setEnabled(true);
                            btnLogin.setText("Login");
                            txtPwd.setText("");
                            return;
                        }
                    }

                    dispose();
                    openDashboard(user);

                } catch (Exception ex) {
                    Throwable cause = ex.getCause();
                    String msg = (cause instanceof SERDSException)
                            ? cause.getMessage() : "Login failed. Check credentials.";
                    JOptionPane.showMessageDialog(LoginFrame.this, msg);
                    btnLogin.setEnabled(true);
                    btnLogin.setText("Login");
                    txtPwd.setText("");
                }
            }
        }.execute();
    }

    // Maps combo display value to DB role name
    private String comboToRole(String comboValue) {
        switch (comboValue.trim()) {
            case "Operator":    return "CALL_OPERATOR";
            case "Coordinator": return "COORDINATOR";
            case "Dispatcher":  return "DISPATCHER";
            case "Responder":   return "RESPONDER";
            case "Admin":       return "ADMIN";
            default:            return "";
        }
    }

    // getRole() returns different string per subclass
    private void openDashboard(User user) {
        String role = user.getRole();
        if      (role.equals("COORDINATOR"))   new CoordinatorFrame((Coordinator) user);
        else if (role.equals("CALL_OPERATOR")) new CallOperatorFrame((CallOperator) user).setVisible(true);
        else if (role.equals("DISPATCHER"))    new DispatcherFrame((Dispatcher) user);
        else if (role.equals("RESPONDER"))     new ResponderFrame((Responder) user);
        else if (role.equals("ADMIN"))         new AdminFrame((Admin) user);
        else JOptionPane.showMessageDialog(null, "Unknown role: " + role);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLogin;
    private javax.swing.JComboBox<String> cmbRole;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPasswordField txtPwd;
    private javax.swing.JTextField txtUsername;
    // End of variables declaration//GEN-END:variables
}
