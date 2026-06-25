package com.method.gui;

import com.method.config.DatabaseConnection;
import com.method.model.Penyewa;
import com.method.service.BookingService; // <-- DITAMBAHKAN import untuk memproses pembatalan

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DashboardPenyewa extends JFrame {

    private Penyewa penyewa;

    private JButton btnBooking;

    private JButton btnReview;

    private JButton btnStatus;

    public DashboardPenyewa(
            Penyewa penyewa) {

        this.penyewa = penyewa;

        setTitle("Dashboard Penyewa");

        setSize(600,300);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE);

        btnBooking =
                new JButton(
                        "Booking Kos");

        btnReview =
                new JButton(
                        "Review Kos");

        btnStatus =
                new JButton(
                        "Lihat Status");

        JPanel panel =
                new JPanel();

        panel.add(btnBooking);

        panel.add(btnReview);

        panel.add(btnStatus);

        add(panel);

        btnBooking.addActionListener(e -> {

            new BookingForm(
                    this.penyewa);

        });

        btnReview.addActionListener(e -> {

            new ReviewForm(
                    this.penyewa);

        });

        btnStatus.addActionListener(e -> {

            tampilkanStatusBooking();

        });

        setVisible(true);
    }

    private void tampilkanStatusBooking() {

        // Query diubah untuk mengambil booking terbaru milik penyewa
        String sql =
                "SELECT * FROM booking "
                + "WHERE penyewa_id=? ORDER BY booking_date DESC";

        StringBuilder sb =
                new StringBuilder();

        String activeBookingId = null;
        String activeBookingStatus = null;

        try (

                Connection conn =
                        DatabaseConnection.getConnection();

                PreparedStatement ps =
                        conn.prepareStatement(sql)

        ) {

            ps.setString(
                    1,
                    penyewa.getUserId());

            ResultSet rs =
                    ps.executeQuery();

            while(rs.next()) {
                String bId = rs.getString("booking_id");
                String status = rs.getString("status");

                // Catat ID booking jika statusnya masih PENDING agar bisa dibatalkan penyewa
                if ("PENDING".equalsIgnoreCase(status)) {
                    activeBookingId = bId;
                    activeBookingStatus = status;
                }

                sb.append("Booking ID : ")
                        .append(bId)
                        .append("\n");

                sb.append("Property ID : ")
                        .append(rs.getString("property_id"))
                        .append("\n");

                sb.append("Status : ")
                        .append(status)
                        .append("\n");

                sb.append(
                        "--------------------------\n");
            }

            if(sb.length() == 0) {

                sb.append(
                        "Belum ada booking.");
            }

            JTextArea area =
                    new JTextArea(
                            sb.toString());

            area.setEditable(false);
            
            // JIKA ADA BOOKING YANG MASIH PENDING, SEDIAKAN TOMBOL BATALKAN
            if (activeBookingId != null) {
                
                Object[] options = {"Batal Booking", "Tutup"};
                int choice = JOptionPane.showOptionDialog(
                        this,
                        new JScrollPane(area),
                        "Status Booking",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.INFORMATION_MESSAGE,
                        null,
                        options,
                        options[1]
                );
                
                // Jika penyewa menekan tombol "Batal Booking"
                if (choice == JOptionPane.YES_OPTION) {
                    int confirm = JOptionPane.showConfirmDialog(
                            this,
                            "Apakah Anda yakin ingin membatalkan booking " + activeBookingId + "?",
                            "Konfirmasi Pembatalan",
                            JOptionPane.YES_NO_OPTION
                    );
                    
                    if (confirm == JOptionPane.YES_OPTION) {
                        BookingService bookingService = new BookingService();
                        // Memanggil fungsi cancelBooking yang merilis properti & mengupdate DB
                        bookingService.cancelBooking(penyewa.getUserId(), activeBookingId);
                        
                        // Hapus data booking dari memori runtime Java penyewa seketika
                        penyewa.setBooking(null);
                        
                        JOptionPane.showMessageDialog(this, "Booking berhasil dibatalkan!");
                    }
                }
            } else {
                // Jika tidak ada booking berstatus PENDING, tampilkan dialog biasa tanpa tombol batal
                JOptionPane.showMessageDialog(
                        this,
                        new JScrollPane(area),
                        "Status Booking",
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage());
        }
    }
}