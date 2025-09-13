package utils;

import db.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class EmergencyUtils {

    // Assign an ambulance to the patient
    public static void assignAmbulance(int patientId, int doctorId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO ambulance_assignments (patient_id, doctor_id, assignment_time) VALUES (?, ?, NOW())";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, patientId);
            stmt.setInt(2, doctorId);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Admit patient to ICU
    public static void admitToICU(int patientId, int doctorId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO icu_admissions (patient_id, doctor_id, admission_time) VALUES (?, ?, NOW())";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, patientId);
            stmt.setInt(2, doctorId);
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Optional: Update blood bank status dynamically
    public static void updateBloodBank(String bloodType, String status) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO blood_bank_updates (blood_type, status, update_time) VALUES (?, ?, NOW())";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, bloodType);
            stmt.setString(2, status); // status can be "available", "urgent", "high_demand"
            stmt.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
