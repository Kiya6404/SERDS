package com.serds.model;

public class Admin extends User {
    public Admin(String userId, String fullName, String username, boolean active) {
        super(userId, fullName, username, active);
    }
    @Override public String getRole()           { return "ADMIN"; }
    @Override public String getDashboardTitle() { return "Admin Dashboard"; }
}
