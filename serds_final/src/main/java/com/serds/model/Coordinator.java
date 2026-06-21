package com.serds.model;

// Aggregation: Coordinator has both CallOperator and Dispatcher roles
public class Coordinator extends User {
    private CallOperator callOperatorRole;
    private Dispatcher   dispatcherRole;

    public Coordinator(String userId, String fullName, String username, boolean active) {
        super(userId, fullName, username, active);
        this.callOperatorRole = new CallOperator(userId, fullName, username, active);
        this.dispatcherRole   = new Dispatcher(userId, fullName, username, active);
    }
    @Override public String getRole()           { return "COORDINATOR"; }
    @Override public String getDashboardTitle() { return "Coordinator Dashboard"; }
    public CallOperator getCallOperatorRole()   { return callOperatorRole; }
    public Dispatcher   getDispatcherRole()     { return dispatcherRole; }
}
