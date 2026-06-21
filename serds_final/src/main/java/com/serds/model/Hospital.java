package com.serds.model;

public class Hospital {
    private String hospitalId;
    private String name;
    private String subCity;
    private String phone;
    private double latitude;
    private double longitude;
    private int    availableBeds;
    private int    emergencyCapacity;

    public Hospital(String hospitalId, String name, String subCity, String phone,
                    double latitude, double longitude, int availableBeds, int emergencyCapacity) {
        this.hospitalId       = hospitalId;
        this.name             = name;
        this.subCity          = subCity;
        this.phone            = phone;
        this.latitude         = latitude;
        this.longitude        = longitude;
        this.availableBeds    = availableBeds;
        this.emergencyCapacity= emergencyCapacity;
    }

    public String getHospitalId()       { return hospitalId; }
    public String getName()             { return name; }
    public String getSubCity()          { return subCity; }
    public String getPhone()            { return phone; }
    public double getLatitude()         { return latitude; }
    public double getLongitude()        { return longitude; }
    public int    getAvailableBeds()    { return availableBeds; }
    public int    getEmergencyCapacity(){ return emergencyCapacity; }
    public void   setAvailableBeds(int b){ this.availableBeds = b; }

    @Override
    public String toString() { return name + " (" + availableBeds + " beds)"; }
}
