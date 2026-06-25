package com.method.service;

import com.method.config.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.method.model.User;
import com.method.model.Penyewa;
import com.method.model.Pemilik;

import com.method.exception.AuthenticationException;

public class UserService {
 
    public User login(
        String username,
        String password)
        throws AuthenticationException {

    try {

        Connection conn =
                DatabaseConnection.getConnection();

        String sql =
                "SELECT * FROM users WHERE username = ? AND password = ?";

        PreparedStatement ps =
                conn.prepareStatement(sql);

        ps.setString(1, username);
        ps.setString(2, password);

        ResultSet rs = ps.executeQuery();

        if(rs.next()) {

            String role =
                    rs.getString("role");

            String userId =
                    rs.getString("user_id");

            if(role.equalsIgnoreCase("pemilik")) {

                return new Pemilik(
                        userId,
                        username,
                        password);
            }

            else if(role.equalsIgnoreCase("penyewa")) {

                return new Penyewa(
                        userId,
                        username,
                        password);
            }
        }

    } catch(Exception e) {

        e.printStackTrace();
    }

    throw new AuthenticationException(
            "Username atau Password salah");
    }

    // ====================================================================
    // METHOD TAMBAHAN: Untuk mengatasi masalah booking aktif setelah dicancel
    // ====================================================================
    public void refreshBookingStatus(Penyewa penyewa) {
        if (penyewa == null) return;

        // Mengecek apakah di database masih ada booking dengan status PENDING atau CONFIRMED
        String sql = "SELECT COUNT(*) FROM booking WHERE penyewa_id = ? AND status IN ('PENDING', 'CONFIRMED')";

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, penyewa.getUserId());
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    // Jika di DB nilainya 0 (tidak ada booking aktif), hapus booking di memori Java
                    penyewa.setBooking(null);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ====================================================================
    // METHOD BARU: Menyimpan Registrasi Akun ke Tabel 'users'
    // ====================================================================
    public boolean registerPenyewa(String userId, String username, String password, String role) {
        // Query menggunakan tabel 'users' sesuai dengan query login Anda
        String sql = "INSERT INTO users (user_id, username, password, role) VALUES (?, ?, ?, ?)";

        try (
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, userId);
            ps.setString(2, username);
            ps.setString(3, password);
            ps.setString(4, role); // Nilainya akan di-set 'PENYEWA'

            int rowsInserted = ps.executeUpdate();
            return rowsInserted > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}