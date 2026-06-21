package com.serds.model;

public class CallOperator extends User {
    public CallOperator(String userId, String fullName, String username, boolean active) {
        super(userId, fullName, username, active);
    }
    @Override public String getRole()           { return "CALL_OPERATOR"; }
    @Override public String getDashboardTitle() { return "Call Operator Dashboard"; }
}
