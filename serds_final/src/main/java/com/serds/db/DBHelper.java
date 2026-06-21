package com.serds.db;

import com.serds.model.*;
import com.serds.util.SERDSException;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

//All database operations in one class.
 

public class DBHelper {

    // login

    public static User login(String username, String password) throws SERDSException {
        String sql = "SELECT user_id, full_name, username, password_hash, is_active " +
                     "FROM users WHERE username = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (!rs.next())
                throw new SERDSException("LOGIN_FAILED", "Username not found.");

            String  userId   = rs.getString("user_id");
            String  fullName = rs.getString("full_name");
            String  uname    = rs.getString("username");
            String  hash     = rs.getString("password_hash");
            boolean active   = rs.getBoolean("is_active");

            if (!active)
                throw new SERDSException("DISABLED", "This account is disabled.");
            if (!password.trim().equals(hash == null ? "" : hash.trim()))
                throw new SERDSException("LOGIN_FAILED", "Incorrect password.");

            List<String> roles = getRoles(con, userId);
            boolean isOp   = roles.contains("CALL_OPERATOR");
            boolean isDisp = roles.contains("DISPATCHER");
            boolean isResp = roles.contains("RESPONDER");
            boolean isAdm  = roles.contains("ADMIN");

            if (isOp && isDisp) return new Coordinator(userId, fullName, uname, active);
            if (isOp)           return new CallOperator(userId, fullName, uname, active);
            if (isDisp)         return new Dispatcher(userId, fullName, uname, active);
            if (isAdm)          return new Admin(userId, fullName, uname, active);
            if (isResp) {
                String[] unit = getUnitForUser(con, userId);
                return new Responder(userId, fullName, uname, active,
                        unit[0], unit[1], unit[2]);
            }
            throw new SERDSException("NO_ROLE", "No role assigned to this account.");

        } catch (SERDSException e) {
            throw e;
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Database error: " + e.getMessage());
        }
    }

    private static List<String> getRoles(Connection con, String userId) throws SQLException {
        List<String> roles = new ArrayList<>();
        String sql = "SELECT r.role_name FROM roles r " +
                     "JOIN user_roles ur ON r.role_id = ur.role_id " +
                     "WHERE ur.user_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) roles.add(rs.getString("role_name"));
        }
        return roles;
    }

    private static String[] getUnitForUser(Connection con, String userId) throws SQLException {
        String sql = "SELECT unit_id, unit_name, agency_type FROM responder_units " +
                     "WHERE assigned_responder_id = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return new String[]{
                rs.getString("unit_id"),
                rs.getString("unit_name"),
                rs.getString("agency_type")
            };
        }
        return new String[]{"", "Unknown Unit", "UNKNOWN"};
    }

    // citizen lookup by phone 

    public static String[] lookupCitizenByPhone(String phone) throws SERDSException {
        String sql = "SELECT full_name, sex, phone, address, sub_city, emergency_contact " +
                     "FROM citizen_profiles WHERE phone = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, phone);
            ResultSet rs = ps.executeQuery();
            if (!rs.next())
                throw new SERDSException("NOT_FOUND", "No citizen found with phone: " + phone);
            return new String[]{
                rs.getString("full_name"),
                rs.getString("sex"),
                rs.getString("phone"),
                rs.getString("address"),
                rs.getString("sub_city"),
                rs.getString("emergency_contact")
            };
        } catch (SERDSException e) {
            throw e;
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Lookup failed: " + e.getMessage());
        }
    }

    // incidents

    public static void saveIncident(Incident inc, String createdByUserId) throws SERDSException {
        String sql = "INSERT INTO incidents(incident_id, incident_type, alert_type, " +
                     "priority_level, status, reporter_name, reporter_sex, reporter_phone, " +
                     "address, sub_city, latitude, longitude, description, created_by, " +
                     "created_at, updated_at) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?,NOW(),NOW())";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1,  inc.getIncidentId());
            ps.setString(2,  inc.getIncidentType());
            ps.setString(3,  inc.getAlertType());
            ps.setString(4,  inc.getPriorityLevel());
            ps.setString(5,  inc.getStatus());
            ps.setString(6,  inc.getReporterName());
            ps.setString(7,  inc.getReporterSex());
            ps.setString(8,  inc.getReporterPhone());
            ps.setString(9,  inc.getAddress());
            ps.setString(10, inc.getSubCity());
            ps.setDouble(11, inc.getLatitude());
            ps.setDouble(12, inc.getLongitude());
            ps.setString(13, inc.getDescription());
            ps.setString(14, createdByUserId);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Could not save incident: " + e.getMessage());
        }
    }

    public static List<Incident> getActiveIncidents() throws SERDSException {
        return queryIncidents(
            "SELECT * FROM incidents WHERE status <> 'CLOSED' " +
            "ORDER BY FIELD(priority_level,'CRITICAL','HIGH','MEDIUM','LOW'), created_at DESC");
    }

    public static List<Incident> getAllIncidents() throws SERDSException {
        return queryIncidents("SELECT * FROM incidents ORDER BY created_at DESC LIMIT 200");
    }

    private static List<Incident> queryIncidents(String sql) throws SERDSException {
        List<Incident> list = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapIncident(rs));
            return list;
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Could not load incidents: " + e.getMessage());
        }
    }

    public static void updateIncidentStatus(String incidentId, String status) throws SERDSException {
        exec("UPDATE incidents SET status=?, updated_at=NOW() WHERE incident_id=?",
             status, incidentId);
    }

    // responder units

    public static List<ResponderUnit> getAllUnits() throws SERDSException {
        List<ResponderUnit> list = new ArrayList<>();
        String sql = "SELECT unit_id, unit_name, agency_type, status, sub_city, " +
                     "latitude, longitude FROM responder_units ORDER BY agency_type, unit_name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new ResponderUnit(
                rs.getString("unit_id"), rs.getString("unit_name"),
                rs.getString("agency_type"), rs.getString("status"),
                rs.getString("sub_city"), rs.getDouble("latitude"), rs.getDouble("longitude")));
            return list;
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Could not load units: " + e.getMessage());
        }
    }

    public static void updateUnitStatus(String unitId, String status) throws SERDSException {
        exec("UPDATE responder_units SET status=? WHERE unit_id=?", status, unitId);
    }

    // resources

    public static List<String[]> getResources(String unitId) throws SERDSException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT id, resource_type, quantity FROM unit_resources WHERE unit_id=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, unitId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new String[]{
                rs.getString("id"), rs.getString("resource_type"), rs.getString("quantity")
            });
            return list;
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Could not load resources: " + e.getMessage());
        }
    }

    public static void addResource(String unitId, String type, int qty) throws SERDSException {
        String sql = "INSERT INTO unit_resources(unit_id, resource_type, quantity) VALUES(?,?,?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, unitId); ps.setString(2, type); ps.setInt(3, qty);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Could not add resource: " + e.getMessage());
        }
    }

    public static void deleteResource(String id) throws SERDSException {
        exec("DELETE FROM unit_resources WHERE id=?", id);
    }

    // disbatch

    public static void dispatchUnit(String incidentId, String unitId,
                                     String issuedByUserId, String notes) throws SERDSException {
        String sql = "INSERT INTO dispatch_orders(dispatch_id, incident_id, unit_id, " +
                     "issued_by, status, notes, issued_at) VALUES(?,?,?,?,'ISSUED',?,NOW())";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newId("DSP")); ps.setString(2, incidentId);
            ps.setString(3, unitId);       ps.setString(4, issuedByUserId);
            ps.setString(5, notes);
            ps.executeUpdate();
            updateUnitStatus(unitId, "DISPATCHED");
            updateIncidentStatus(incidentId, "DISPATCHED");
        } catch (SERDSException e) {
            throw e;
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Dispatch failed: " + e.getMessage());
        }
    }

    public static List<String[]> getDispatchesForUnit(String unitId) throws SERDSException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT d.dispatch_id, d.incident_id, i.incident_type, " +
                     "i.priority_level, i.address, i.sub_city, d.status, d.notes " +
                     "FROM dispatch_orders d JOIN incidents i ON d.incident_id=i.incident_id " +
                     "WHERE d.unit_id=? AND d.status NOT IN ('RESOLVED','CANCELLED') " +
                     "ORDER BY d.issued_at DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, unitId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(new String[]{
                rs.getString("dispatch_id"), rs.getString("incident_id"),
                rs.getString("incident_type"), rs.getString("priority_level"),
                rs.getString("address") + ", " + rs.getString("sub_city"),
                rs.getString("status"), rs.getString("notes")
            });
            return list;
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Could not load dispatches: " + e.getMessage());
        }
    }

    public static void updateDispatchStatus(String dispatchId, String status) throws SERDSException {
        exec("UPDATE dispatch_orders SET status=? WHERE dispatch_id=?", status, dispatchId);
    }

    public static void saveReport(String incidentId, String userId, String content) throws SERDSException {
        String sql = "INSERT INTO incident_reports(report_id, incident_id, submitted_by, " +
                     "content, submitted_at) VALUES(?,?,?,?,NOW())";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, newId("RPT")); ps.setString(2, incidentId);
            ps.setString(3, userId);       ps.setString(4, content);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Could not save report: " + e.getMessage());
        }
    }
    //to see report submitted by responders
    public static List<String[]> getReportsForIncident(String incidentId) throws SERDSException {
    List<String[]> list = new ArrayList<>();
    String sql = "SELECT r.submitted_at, u.full_name, r.content " +
                 "FROM incident_reports r " +
                 "JOIN users u ON r.submitted_by = u.user_id " +
                 "WHERE r.incident_id = ? ORDER BY r.submitted_at DESC";
    try (Connection con = DBConnection.getConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, incidentId);
        ResultSet rs = ps.executeQuery();
        while (rs.next()) {
            list.add(new String[]{
                rs.getTimestamp("submitted_at").toString(),
                rs.getString("full_name"),
                rs.getString("content")
            });
        }
        return list;
    } catch (Exception e) {
        throw new SERDSException("DB_ERROR", "Could not load reports: " + e.getMessage());
    }
}

    // hospitals 

    public static List<Hospital> getHospitals() throws SERDSException {
        List<Hospital> list = new ArrayList<>();
        String sql = "SELECT hospital_id, name, sub_city, phone, latitude, longitude, " +
                     "available_beds, emergency_capacity FROM hospitals ORDER BY name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new Hospital(
                rs.getString("hospital_id"), rs.getString("name"),
                rs.getString("sub_city"), rs.getString("phone"),
                rs.getDouble("latitude"), rs.getDouble("longitude"),
                rs.getInt("available_beds"), rs.getInt("emergency_capacity")));
            return list;
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Could not load hospitals: " + e.getMessage());
        }
    }

    public static void notifyHospital(String incidentId, String hospitalId,
                                       String userId) throws SERDSException {
        String sql = "INSERT INTO hospital_notifications(incident_id, hospital_id, " +
                     "sent_by, sent_at) VALUES(?,?,?,NOW())";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, incidentId); ps.setString(2, hospitalId); ps.setString(3, userId);
            ps.executeUpdate();
            exec("UPDATE hospitals SET available_beds=GREATEST(0,available_beds-1)," +
                 "last_updated=NOW() WHERE hospital_id=?", hospitalId);
        } catch (SERDSException e) {
            throw e;
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Hospital notify failed: " + e.getMessage());
        }
    }

    // admin-users

    public static List<String[]> getAllUsers() throws SERDSException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT u.user_id, u.full_name, u.username, u.is_active, " +
                     "GROUP_CONCAT(r.role_name SEPARATOR ', ') AS roles " +
                     "FROM users u LEFT JOIN user_roles ur ON u.user_id=ur.user_id " +
                     "LEFT JOIN roles r ON ur.role_id=r.role_id " +
                     "GROUP BY u.user_id, u.full_name, u.username, u.is_active " +
                     "ORDER BY u.full_name";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new String[]{
                rs.getString("user_id"), rs.getString("full_name"),
                rs.getString("username"),
                rs.getBoolean("is_active") ? "Active" : "Disabled",
                rs.getString("roles")
            });
            return list;
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Could not load users: " + e.getMessage());
        }
    }

    public static void addUser(String userId, String fullName, String username,
                                String password, String role) throws SERDSException {
        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO users(user_id,full_name,username,password_hash,is_active,created_at)" +
                    " VALUES(?,?,?,?,TRUE,NOW())")) {
                ps.setString(1, userId); ps.setString(2, fullName);
                ps.setString(3, username); ps.setString(4, password);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO user_roles(user_id,role_id) " +
                    "SELECT ?,role_id FROM roles WHERE role_name=?")) {
                ps.setString(1, userId); ps.setString(2, role);
                ps.executeUpdate();
            }
            auditInternal(con, "admin", "ADD_USER", username, "role:" + role);
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Could not add user: " + e.getMessage());
        }
    }

    public static void toggleUserActive(String userId, boolean active,
                                         String adminUsername) throws SERDSException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE users SET is_active=? WHERE user_id=?")) {
            ps.setBoolean(1, active); ps.setString(2, userId);
            ps.executeUpdate();
            auditInternal(con, adminUsername,
                    active ? "ACTIVATE_USER" : "DEACTIVATE_USER", userId, null);
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Could not update user: " + e.getMessage());
        }
    }

    public static void deleteUser(String userId, String adminUsername) throws SERDSException {
        try (Connection con = DBConnection.getConnection()) {
            auditInternal(con, adminUsername, "DELETE_USER", userId, null);
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM user_roles WHERE user_id=?")) {
                ps.setString(1, userId); ps.executeUpdate();
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM users WHERE user_id=?")) {
                ps.setString(1, userId); ps.executeUpdate();
            }
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Could not delete user: " + e.getMessage());
        }
    }

    // audit-log

    public static List<String[]> getAuditLog() throws SERDSException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT logged_at, actor_username, action, target, details " +
                     "FROM audit_log ORDER BY logged_at DESC LIMIT 200";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(new String[]{
                rs.getString("logged_at"),
                rs.getString("actor_username"),
                rs.getString("action"),
                rs.getString("target"),
                rs.getString("details")
            });
            return list;
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "Could not load audit log: " + e.getMessage());
        }
    }

    /** Public audit write — used by UI classes */
    public static void writeAudit(String actor, String action, String target, String details) {
        try (Connection con = DBConnection.getConnection()) {
            auditInternal(con, actor, action, target, details);
        } catch (Exception e) {
            System.err.println("Audit write failed: " + e.getMessage());
        }
    }

    private static void auditInternal(Connection con, String actor, String action,
                                       String target, String details) throws SQLException {
        String sql = "INSERT INTO audit_log(actor_username,action,target,details,logged_at) " +
                     "VALUES(?,?,?,?,NOW())";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, actor); ps.setString(2, action);
            ps.setString(3, target); ps.setString(4, details);
            ps.executeUpdate();
        }
    }

    // helpers

    public static String newId(String prefix) {
        return prefix + "-" + System.currentTimeMillis();
    }

    private static void exec(String sql, String... params) throws SERDSException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setString(i + 1, params[i]);
            ps.executeUpdate();
        } catch (Exception e) {
            throw new SERDSException("DB_ERROR", "DB update failed: " + e.getMessage());
        }
    }

    private static Incident mapIncident(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        LocalDateTime dt = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
        return new Incident(
            rs.getString("incident_id"),  rs.getString("incident_type"),
            rs.getString("alert_type"),   rs.getString("priority_level"),
            rs.getString("status"),
            rs.getString("reporter_name"), rs.getString("reporter_sex"),
            rs.getString("reporter_phone"),
            rs.getString("address"),      rs.getString("sub_city"),
            rs.getDouble("latitude"),     rs.getDouble("longitude"),
            rs.getString("description"),  dt);
    }
}
