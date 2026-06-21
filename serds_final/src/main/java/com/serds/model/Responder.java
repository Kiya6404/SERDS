package com.serds.model;

public class Responder extends User {
    private String unitId;
    private String unitName;
    private String agencyType;

    public Responder(String userId, String fullName, String username, boolean active,
                     String unitId, String unitName, String agencyType) {
        super(userId, fullName, username, active);
        this.unitId     = unitId;
        this.unitName   = unitName;
        this.agencyType = agencyType;
    }
    @Override public String getRole()           { return "RESPONDER"; }
    @Override public String getDashboardTitle() { return "Responder Dashboard — " + unitName; }
    public String getUnitId()     { return unitId; }
    public String getUnitName()   { return unitName; }
    public String getAgencyType() { return agencyType; }
}
