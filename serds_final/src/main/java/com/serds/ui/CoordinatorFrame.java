package com.serds.ui;

import com.serds.model.Coordinator;
import javax.swing.*;
import java.awt.*;


 // Coordinator sees both Incident Form and Dispatch Dashboard in one window.
 
public class CoordinatorFrame extends JFrame {

    public CoordinatorFrame(Coordinator user) {
        setTitle("AAECC — " + user.getDashboardTitle());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1300, 860);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        add(UIHelper.headerBar(user.getDashboardTitle(),
                user.getFullName(), this), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();

        // Tab 1: Incident form — same frame as CallOperator but embedded
        // We create a CallOperatorFrame and extract its content panel
        CallOperatorFrame callFrame = new CallOperatorFrame(user.getCallOperatorRole());
        // Grab the content before it becomes visible
        JPanel callContent = callFrame.buildForm();
        callFrame.dispose(); // close the extra window immediately
        tabs.addTab("Phone Call — Incident Form", new JScrollPane(callContent));

        // Tab 2: Dispatcher panel — reusable JPanel version
        tabs.addTab("Dispatch Dashboard",
                new DispatcherPanel(user.getUsername(), user.getUserId()));

        add(tabs, BorderLayout.CENTER);
        setVisible(true);
    }
}
