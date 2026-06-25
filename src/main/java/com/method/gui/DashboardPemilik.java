package com.method.gui;

import com.method.config.DatabaseConnection;

import javax.swing.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DashboardPemilik extends JFrame {

    private JButton btnTambah;

    private JButton btnLihat;

    private JButton btnReview;

    private JButton btnBooking;

    public DashboardPemilik() {

        setTitle("Dashboard Pemilik");

        setSize(700,400);

        setLocationRelativeTo(null);

        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE);

        btnTambah =
                new JButton(
                        "Tambah Property");

        btnLihat =
                new JButton(
                        "Daftar Property");

        btnReview =
                new JButton(
                        "Lihat Review");

        btnBooking =
                new JButton(
                        "Kelola Booking");

        JPanel panel =
                new JPanel();

        panel.add(btnTambah);

        panel.add(btnLihat);

        panel.add(btnReview);

        panel.add(btnBooking);

        add(panel);

        btnTambah.addActionListener(e -> {

            new PropertyForm();

        });

        btnLihat.addActionListener(e -> {

            new PropertyTableFrame();

        });

        btnReview.addActionListener(e -> {

            tampilkanReview();

        });

        btnBooking.addActionListener(e -> {

            new BookingTableFrame();

        });

        setVisible(true);
    }

    private void tampilkanReview() {

        String sql =
                "SELECT * FROM review";

        StringBuilder sb =
                new StringBuilder();

        try (

                Connection conn =
                        DatabaseConnection.getConnection();

                PreparedStatement ps =
                        conn.prepareStatement(sql);

                ResultSet rs =
                        ps.executeQuery()

        ) {

            while(rs.next()) {

                sb.append("Review ID : ")
                        .append(
                                rs.getString("review_id"))
                        .append("\n");

                sb.append("Property ID : ")
                        .append(
                                rs.getString("property_id"))
                        .append("\n");

                sb.append("Penyewa ID : ")
                        .append(
                                rs.getString("penyewa_id"))
                        .append("\n");

                sb.append("Rating : ")
                        .append(
                                rs.getInt("rating"))
                        .append("\n");

                sb.append("Komentar : ")
                        .append(
                                rs.getString("comment"))
                        .append("\n");

                sb.append(
                        "--------------------------\n");
            }

            if(sb.length() == 0) {

                sb.append(
                        "Belum ada review.");
            }

            JTextArea area =
                    new JTextArea(
                            sb.toString());

            area.setEditable(false);

            JOptionPane.showMessageDialog(
                    this,
                    new JScrollPane(area),
                    "Daftar Review",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage());
        }
    }
}

