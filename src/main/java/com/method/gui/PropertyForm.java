package com.method.gui;

import com.method.model.LocationArea;
import com.method.model.Property;
import com.method.service.PropertyService;

import javax.swing.*;
import java.awt.*;

public class PropertyForm extends JFrame {

    JTextField txtId;
    JTextField txtNama;
    JTextField txtHarga;
    JTextArea txtDeskripsi; // <-- Ditambahkan field deskripsi agar sinkron dengan model Anda

    JComboBox<LocationArea> cmbLokasi;
    JButton btnSave;
    PropertyService propertyService;
    
    private boolean isEditMode = false; // Penanda apakah form sedang dipakai untuk EDIT atau TAMBAH

    // ====================================================================
    // CONSTRUCTOR 1: Untuk TAMBAH Properti Baru (Bawaan Anda)
    // ====================================================================
    public PropertyForm() {
        initComponent();
        setTitle("Tambah Property");
        txtId.setEditable(true); // ID bisa diketik saat tambah baru
    }

    // ====================================================================
    // CONSTRUCTOR 2: Overloaded Constructor untuk mode EDIT Properti
    // ====================================================================
    public PropertyForm(Property property) {
        initComponent();
        setTitle("Edit Property");
        this.isEditMode = true;

        // Isi form otomatis dengan data properti lama yang mau diedit
        txtId.setText(property.getPropertyId());
        txtId.setEditable(false); // ID Utama (Primary Key) tidak boleh diubah saat edit
        txtNama.setText(property.getPropertyName());
        txtHarga.setText(String.valueOf(property.getPricePerMonth()));
        txtDeskripsi.setText(property.getDescription());
        cmbLokasi.setSelectedItem(property.getLocation());
    }

    // Memisahkan inisialisasi UI agar tidak duplikasi kode di kedua constructor
    private void initComponent() {
        propertyService = new PropertyService();
        setSize(500, 400); // Ukuran sedikit dinaikkan untuk menampung deskripsi
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        txtId = new JTextField();
        txtNama = new JTextField();
        txtHarga = new JTextField();
        txtDeskripsi = new JTextArea(3, 20); // Tambah komponen deskripsi

        cmbLokasi = new JComboBox<>(LocationArea.values());
        btnSave = new JButton("Save");

        // Mengubah baris grid menjadi 6 karena ada tambahan field deskripsi
        setLayout(new GridLayout(6, 2, 5, 5));

        add(new JLabel("ID"));
        add(txtId);

        add(new JLabel("Nama"));
        add(txtNama);

        add(new JLabel("Harga"));
        add(txtHarga);

        add(new JLabel("Deskripsi"));
        add(new JScrollPane(txtDeskripsi)); // Menggunakan scrollpane agar teks deskripsi aman

        add(new JLabel("Lokasi"));
        add(cmbLokasi);

        add(new JLabel(""));
        add(btnSave);

        btnSave.addActionListener(e -> saveProperty());

        setVisible(true);
    }

    private void saveProperty() {
        // Validasi input kosong agar tidak error
        if (txtId.getText().trim().isEmpty() || txtNama.getText().trim().isEmpty() || txtHarga.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua field input wajib diisi!");
            return;
        }

        try {
            String id = txtId.getText();
            String nama = txtNama.getText();
            double harga = Double.parseDouble(txtHarga.getText());
            LocationArea lokasi = (LocationArea) cmbLokasi.getSelectedItem();
            String deskripsi = txtDeskripsi.getText().trim().isEmpty() ? "Kos Baru" : txtDeskripsi.getText();

            // Cek mode form
            if (isEditMode) {
                // Jika dalam mode EDIT, panggil updateProperty (kos dianggap default true/tersedia saat diedit di sini)
                propertyService.updateProperty(id, nama, harga, deskripsi, true, lokasi);
                JOptionPane.showMessageDialog(this, "Property berhasil diperbarui!");
            } else {
                // Jika dalam mode TAMBAH, panggil addProperty
                Property property = new Property(id, nama, harga, lokasi, deskripsi);
                property.setAvailable(true); // Set default tersedia saat pertama ditambahkan
                
                propertyService.addProperty(property);
                JOptionPane.showMessageDialog(this, "Property berhasil ditambahkan!");
            }

            dispose();

        } catch (NumberFormatException e) {
            // Menangkap error jika user memasukkan huruf di field harga
            JOptionPane.showMessageDialog(this, "Input harga harus berupa angka valid!");
        }
    }
}