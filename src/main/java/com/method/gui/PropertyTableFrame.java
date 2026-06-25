package com.method.gui;

import com.method.model.LocationArea;
import com.method.model.Property;
import com.method.service.PropertyService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*; // <-- Ditambahkan untuk kebutuhan layouting BorderLayout dan JPanel

public class PropertyTableFrame extends JFrame {

private JTable table;
private DefaultTableModel model;
private PropertyService propertyService;
private JButton btnEdit;   // <-- Ditambahkan tombol edit
private JButton btnDelete; // <-- Ditambahkan tombol delete

public PropertyTableFrame() {

    propertyService = new PropertyService();

    setTitle("Daftar Property");
    setLayout(new BorderLayout()); // <-- Set layout utama ke BorderLayout agar bisa menampung panel tombol di bawah

    model = new DefaultTableModel();

    model.addColumn("ID");
    model.addColumn("Nama");
    model.addColumn("Harga");
    model.addColumn("Lokasi");

    table = new JTable(model);

    loadData();

    // Masukkan tabel ke bagian tengah frame
    add(new JScrollPane(table), BorderLayout.CENTER);

    // ====================================================================
    // PANEL TOMBOL AKSI (EDIT & DELETE)
    // ====================================================================
    JPanel panelButton = new JPanel();
    btnEdit = new JButton("EDIT KOS");
    btnDelete = new JButton("HAPUS KOS");

    panelButton.add(btnEdit);
    panelButton.add(btnDelete);
    add(panelButton, BorderLayout.SOUTH); // Meletakkan panel tombol di bawah tabel

    // LOGIKA TOMBOL EDIT KOS
    btnEdit.addActionListener(e -> {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih kos yang ingin diedit terlebih dahulu!");
            return;
        }

        String propertyId = model.getValueAt(row, 0).toString();
        String oldName = model.getValueAt(row, 1).toString();
        String oldPrice = model.getValueAt(row, 2).toString();

        // 1. Ambil data lama secara detail untuk bahan modal dialog edit
        Property selectedProperty = null;
        for (Property p : propertyService.getAllProperties()) {
            if (p.getPropertyId().equals(propertyId)) {
                selectedProperty = p;
                break;
            }
        }

        if (selectedProperty == null) return;

        // 2. Tampilkan input dialog beruntun untuk memodifikasi field data kos
        String newName = JOptionPane.showInputDialog(this, "Masukkan Nama Kos Baru:", oldName);
        if (newName == null || newName.trim().isEmpty()) return;

        String priceInput = JOptionPane.showInputDialog(this, "Masukkan Harga Baru:", oldPrice);
        if (priceInput == null || priceInput.trim().isEmpty()) return;

        String newDescription = JOptionPane.showInputDialog(this, "Masukkan Deskripsi Baru:", selectedProperty.getDescription());
        if (newDescription == null) return;

        // Pilihan Area Kos via Dropdown Box (Enum)
        LocationArea newLocation = (LocationArea) JOptionPane.showInputDialog(
                this, 
                "Pilih Area Lokasi Kos:", 
                "Edit Lokasi", 
                JOptionPane.QUESTION_MESSAGE, 
                null, 
                LocationArea.values(), 
                selectedProperty.getLocation()
        );
        if (newLocation == null) return;

        // Pilihan Ketersediaan Kos
        int statusChoice = JOptionPane.showConfirmDialog(this, "Apakah kos ini tersedia untuk disewa?", "Status Ketersediaan", JOptionPane.YES_NO_OPTION);
        boolean newAvailable = (statusChoice == JOptionPane.YES_OPTION);

        try {
            double newPrice = Double.parseDouble(priceInput);
            
            // Eksekusi pembaruan ke database lewat Service
            propertyService.updateProperty(propertyId, newName, newPrice, newDescription, newAvailable, newLocation);
            
            JOptionPane.showMessageDialog(this, "Data properti kos berhasil diperbarui!");
            loadData(); // Memuat ulang tabel

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Input harga tidak valid! Harus berupa angka.");
        }
    });

    // LOGIKA TOMBOL HAPUS KOS
    btnDelete.addActionListener(e -> {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih kos yang ingin dihapus terlebih dahulu!");
            return;
        }

        String propertyId = model.getValueAt(row, 0).toString();
        String name = model.getValueAt(row, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Apakah Anda yakin ingin menghapus properti \"" + name + "\" secara permanen?", 
                "Konfirmasi Hapus Properti", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            // Eksekusi penghapusan dari database lewat Service
            propertyService.deleteProperty(propertyId);
            JOptionPane.showMessageDialog(this, "Properti berhasil dihapus dari database!");
            loadData(); // Memuat ulang tabel
        }
    });

    setSize(700, 400);
    setLocationRelativeTo(null);
    setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    setVisible(true);
}

private void loadData() {

    model.setRowCount(0);

    try {

        for(Property p :
                propertyService.getAllProperties()) {

            model.addRow(new Object[]{
                    p.getPropertyId(),
                    p.getPropertyName(),
                    p.getPricePerMonth(),
                    p.getLocation()
            });
        }

    } catch(Exception e) {

        JOptionPane.showMessageDialog(
                this,
                e.getMessage());
    }
}

}