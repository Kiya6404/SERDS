package com.serds.model;

import java.io.Serializable;
import java.time.LocalDateTime;

//  encapsulation, Serializable (object streams)
public class Incident implements Serializable {

    private static final long serialVersionUID = 1L;

    private String        incidentId;
    private String        incidentType;
    private String        alertType;
    private String        priorityLevel;
    private String        status;
    private String        reporterName;
    private String        reporterSex;
    private String        reporterPhone;
    private String        address;
    private String        subCity;
    private double        latitude;
    private double        longitude;
    private String        description;
    private LocalDateTime createdAt;

    public Incident(String incidentId, String incidentType, String alertType,
                    String priorityLevel, String status,
                    String reporterName, String reporterSex, String reporterPhone,
                    String address, String subCity,
                    double latitude, double longitude,
                    String description, LocalDateTime createdAt) {
        this.incidentId    = incidentId;
        this.incidentType  = incidentType;
        this.alertType     = alertType;
        this.priorityLevel = priorityLevel;
        this.status        = status;
        this.reporterName  = reporterName;
        this.reporterSex   = reporterSex;
        this.reporterPhone = reporterPhone;
        this.address       = address;
        this.subCity       = subCity;
        this.latitude      = latitude;
        this.longitude     = longitude;
        this.description   = description;
        this.createdAt     = createdAt;
    }

    public boolean needsHospital() {
        return "MEDICAL".equals(incidentType) || "ACCIDENT".equals(incidentType);
    }

    public String        getIncidentId()    { return incidentId; }
    public String        getIncidentType()  { return incidentType; }
    public String        getAlertType()     { return alertType; }
    public String        getPriorityLevel() { return priorityLevel; }
    public String        getStatus()        { return status; }
    public String        getReporterName()  { return reporterName; }
    public String        getReporterSex()   { return reporterSex; }
    public String        getReporterPhone() { return reporterPhone; }
    public String        getAddress()       { return address; }
    public String        getSubCity()       { return subCity; }
    public double        getLatitude()      { return latitude; }
    public double        getLongitude()     { return longitude; }
    public String        getDescription()   { return description; }
    public LocalDateTime getCreatedAt()     { return createdAt; }
    public void          setStatus(String s){ this.status = s; }

    @Override
    public String toString() {
        return "[" + incidentId + "] " + incidentType + " — " + subCity;
    }
}
