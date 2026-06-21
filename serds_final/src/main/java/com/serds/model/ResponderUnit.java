package com.serds.model;


public class ResponderUnit {

    private String unitId;
    private String unitName;
    private String agencyType;
    private String status;
    private String subCity;
    private double latitude;
    private double longitude;

    public ResponderUnit(String unitId, String unitName, String agencyType,
                         String status, String subCity, double latitude, double longitude) {
        this.unitId     = unitId;
        this.unitName   = unitName;
        this.agencyType = agencyType;
        this.status     = status;
        this.subCity    = subCity;
        this.latitude   = latitude;
        this.longitude  = longitude;
    }

    /** Haversine distance in km */
    public double distanceTo(double lat, double lng) {
        double R    = 6371.0;
        double dLat = Math.toRadians(lat - this.latitude);
        double dLng = Math.toRadians(lng - this.longitude);
        double a    = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                    + Math.cos(Math.toRadians(this.latitude))
                    * Math.cos(Math.toRadians(lat))
                    * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    public String getUnitId()     { return unitId; }
    public String getUnitName()   { return unitName; }
    public String getAgencyType() { return agencyType; }
    public String getStatus()     { return status; }
    public String getSubCity()    { return subCity; }
    public double getLatitude()   { return latitude; }
    public double getLongitude()  { return longitude; }
    public void   setStatus(String s) { this.status = s; }

    @Override public String toString() { return unitName + " [" + status + "]"; }
}
