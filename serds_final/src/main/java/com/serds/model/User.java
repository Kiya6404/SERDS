package com.serds.model;

public abstract class User {
    private String userId;
    private String fullName;
    private String username;
    private boolean active;

    public User(String userId, String fullName, String username, boolean active) {
        this.userId   = userId;
        this.fullName = fullName;
        this.username = username;
        this.active   = active;
    }

    public abstract String getRole();
    public abstract String getDashboardTitle();

    public String  getUserId()   { return userId; }
    public String  getFullName() { return fullName; }
    public String  getUsername() { return username; }
    public boolean isActive()    { return active; }
    public void    setActive(boolean active) { this.active = active; }

    @Override
    public String toString() { return fullName + " [" + getRole() + "]"; }
}
