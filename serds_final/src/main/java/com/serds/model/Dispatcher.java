package com.serds.model;

public class Dispatcher extends User {
    public Dispatcher(String userId, String fullName, String username, boolean active) {
        super(userId, fullName, username, active);
    }
    @Override public String getRole()           { return "DISPATCHER"; }
    @Override public String getDashboardTitle() { return "Dispatcher Dashboard"; }
}
