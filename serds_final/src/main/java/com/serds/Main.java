package com.serds;

import com.serds.db.DatabaseInitializer;
import com.serds.ui.CitizenSimulatorFrame;
import com.serds.ui.LoginFrame;
import javax.swing.*;


public class Main {
    public static void main(String[] args) {
        // Initialize DB schema and seed data
        new DatabaseInitializer().initialize();

            new LoginFrame().setVisible(true);
            new CitizenSimulatorFrame(); // floating silent alert simulator
        
    }
}
