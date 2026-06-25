package com.method.service;

import com.method.config.DatabaseConnection;

import com.method.exception.InvalidBookingException;
import com.method.exception.PropertyUnavailableException;

import com.method.model.Booking;
import com.method.model.Property;
import com.method.model.Penyewa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet; // <-- Ditambahkan untuk membaca hasil query SELECT
import java.sql.Timestamp;

public class BookingService {

    public Booking createBooking(
            Penyewa penyewa,
            Property property)
            throws InvalidBookingException,
                   PropertyUnavailableException {

        if (property == null) {

            throw new InvalidBookingException(
                    "Property belum dipilih");
        }

        if (!property.isAvailable()) {

            throw new PropertyUnavailableException(
                    "Kos sudah dibooking");
        }

        if (penyewa.getBooking() != null) {

            throw new InvalidBookingException(
                    "Anda sudah memiliki booking aktif");
        }

        String bookingId =
                "BK"
                + String.format(
                        "%03d",
                        (int)(Math.random() * 1000));

        Booking booking =
                new Booking(
                        bookingId,
                        property);

        booking.createBooking();

        property.setAvailable(false);

        penyewa.setBooking(booking);

        String sql =
                "INSERT INTO booking "
                + "(booking_id, property_id, penyewa_id, booking_date, status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (

                Connection conn =
                        DatabaseConnection.getConnection();

                PreparedStatement ps =
                        conn.prepareStatement(sql)

        ) {

            ps.setString(
                    1,
                    bookingId);

            ps.setString(
                    2,
                    property.getPropertyId());

            ps.setString(
                    3,
                    penyewa.getUserId());

            ps.setTimestamp(
                    4,
                    new Timestamp(System.currentTimeMillis()));

            ps.setString(
                    5,
                    "PENDING");

            ps.executeUpdate();

            System.out.println(
                    "Booking berhasil disimpan");

        } catch (Exception e) {

            e.printStackTrace();
        }

        return booking;
    }

    public void updateBookingStatus(
            String bookingId,
            String status) {

        String sql =
                "UPDATE booking "
                + "SET status=? "
                + "WHERE booking_id=?";

        try (

                Connection conn =
                        DatabaseConnection.getConnection();

                PreparedStatement ps =
                        conn.prepareStatement(sql)

        ) {

            ps.setString(
                    1,
                    status);

            ps.setString(
                    2,
                    bookingId);

            ps.executeUpdate();

            System.out.println(
                    "Status booking berhasil diupdate");

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    // ====================================================================
    // PERBAIKAN TOTAL: Fitur Batal Booking + Menggunakan Kolom 'available'
    // ====================================================================
    public void cancelBooking(String penyewaId, String bookingId) {
        
        // 1. Ambil property_id terkait sebelum data status booking diubah
        String sqlGetProperty = "SELECT property_id FROM booking WHERE booking_id = ?";
        
        // 2. Ubah status booking menjadi CANCELLED
        String sqlCancelBooking = "UPDATE booking SET status = 'CANCELLED' WHERE booking_id = ?";
        
        // 3. FIX: Nama kolom disesuaikan menjadi 'available' sesuai database Anda
        String sqlReleaseProperty = "UPDATE property SET available = true WHERE property_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            
            // Mengaktifkan Transaction (setAutoCommit false) supaya eksekusi query sinkron & aman
            conn.setAutoCommit(false); 

            String propertyId = null;
            try (PreparedStatement psGet = conn.prepareStatement(sqlGetProperty)) {
                psGet.setString(1, bookingId);
                try (ResultSet rs = psGet.executeQuery()) {
                    if (rs.next()) {
                        propertyId = rs.getString("property_id");
                    }
                }
            }

            // Jika property_id ditemukan, eksekusi pembatalan menyeluruh
            if (propertyId != null) {
                
                // Eksekusi Update Status Booking
                try (PreparedStatement psCancel = conn.prepareStatement(sqlCancelBooking)) {
                    psCancel.setString(1, bookingId);
                    psCancel.executeUpdate();
                }

                // Eksekusi Kembalikan Ketersediaan Kos
                try (PreparedStatement psRelease = conn.prepareStatement(sqlReleaseProperty)) {
                    psRelease.setString(1, propertyId);
                    psRelease.executeUpdate();
                }

                // Commit semua perubahan secara permanen ke database
                conn.commit();
                System.out.println("Booking " + bookingId + " berhasil dibatalkan. Kos " + propertyId + " kini tersedia kembali.");
            } else {
                conn.rollback();
                System.out.println("Gagal membatalkan booking: Data property tidak ditemukan.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ====================================================================
    // METHOD BARU: Menghapus data booking secara permanen dari database
    // ====================================================================
    public void deleteBooking(String bookingId) {
        
        // 1. Ambil property_id terkait sebelum datanya dihapus
        String sqlGetProperty = "SELECT property_id FROM booking WHERE booking_id = ?";
        
        // 2. Hapus baris data booking dari database secara permanen
        String sqlDeleteBooking = "DELETE FROM booking WHERE booking_id = ?";
        
        // 3. Kembalikan status ketersediaan properti menjadi tersedia kembali
        String sqlReleaseProperty = "UPDATE property SET available = true WHERE property_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            
            conn.setAutoCommit(false); // Mengaktifkan Transaction demi keamanan data

            String propertyId = null;
            try (PreparedStatement psGet = conn.prepareStatement(sqlGetProperty)) {
                psGet.setString(1, bookingId);
                try (ResultSet rs = psGet.executeQuery()) {
                    if (rs.next()) {
                        propertyId = rs.getString("property_id");
                    }
                }
            }

            // Eksekusi penghapusan fisik jika data booking ditemukan
            if (propertyId != null) {
                
                // Hapus baris data booking
                try (PreparedStatement psDelete = conn.prepareStatement(sqlDeleteBooking)) {
                    psDelete.setString(1, bookingId);
                    psDelete.executeUpdate();
                }

                // Kembalikan status kos menjadi tersedia kembali
                try (PreparedStatement psRelease = conn.prepareStatement(sqlReleaseProperty)) {
                    psRelease.setString(1, propertyId);
                    psRelease.executeUpdate();
                }

                conn.commit(); // Eksekusi sukses, simpan permanen
                System.out.println("Booking " + bookingId + " berhasil dihapus secara permanen dari database.");
            } else {
                conn.rollback();
                System.out.println("Gagal menghapus booking: Data booking tidak valid.");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}