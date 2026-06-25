package com.method.gui;

import com.method.config.DatabaseConnection;
import com.method.service.BookingService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class BookingTableFrame extends JFrame {

    private JTable table;

    private DefaultTableModel model;

    private JButton btnConfirm;

    private JButton btnCancel;
    
    private JButton btnDelete; // <-- 1. Deklarasi variabel tombol hapus

    private BookingService bookingService;

    public BookingTableFrame() {

        bookingService = new BookingService();

        setTitle("Kelola Booking");
        setSize(800,400);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        model = new DefaultTableModel();
        model.addColumn("Booking ID");
        model.addColumn("Property ID");
        model.addColumn("Penyewa ID");
        model.addColumn("Status");

        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JPanel panelButton = new JPanel();
        btnConfirm = new JButton("CONFIRMED");
        btnCancel = new JButton("CANCELLED");
        btnDelete = new JButton("DELETED"); // 

        panelButton.add(btnConfirm);
        panelButton.add(btnCancel);
        panelButton.add(btnDelete); // <-- 3. Masukkan tombol hapus ke dalam panel layout
        
        add(panelButton, BorderLayout.SOUTH);

        loadBooking();

        btnConfirm.addActionListener(e -> {
            updateStatus("CONFIRMED");
        });

        btnCancel.addActionListener(e -> {
            updateStatus("CANCELLED");
        });
        
        // 4. Tambahkan event listener untuk tombol hapus permanen
        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();

            if(row == -1) {
                JOptionPane.showMessageDialog(this, "Pilih booking terlebih dahulu");
                return;
            }

            String bookingId = model.getValueAt(row, 0).toString();
            
            // Konfirmasi ulang sebelum melakukan penghapusan fisik di database
            int confirm = JOptionPane.showConfirmDialog(this, 
                    "Apakah Anda yakin ingin MENGHAPUS PERMANEN data booking " + bookingId + "?", 
                    "Konfirmasi Hapus Data", JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                bookingService.deleteBooking(bookingId);
                JOptionPane.showMessageDialog(this, "Data booking berhasil dihapus dari database!");
                loadBooking(); // Muat ulang isi tabel agar sinkron
            }
        });

        setVisible(true);
    }

    private void loadBooking() {
        model.setRowCount(0);
        String sql = "SELECT * FROM booking";

        try (
                Connection conn = DatabaseConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            while(rs.next()) {
                model.addRow(new Object[] {
                        rs.getString("booking_id"),
                        rs.getString("property_id"),
                        rs.getString("penyewa_id"),
                        rs.getString("status")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateStatus(String status) {
        int row = table.getSelectedRow();

        if(row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih booking terlebih dahulu");
            return;
        }

        String bookingId = model.getValueAt(row, 0).toString();
        
        if ("CANCELLED".equals(status)) {
            String penyewaId = model.getValueAt(row, 2).toString();
            bookingService.cancelBooking(penyewaId, bookingId);
            
        } else {
            bookingService.updateBookingStatus(bookingId, status);
        }

        JOptionPane.showMessageDialog(this, "Status booking berhasil diubah");
        loadBooking();
    }
}