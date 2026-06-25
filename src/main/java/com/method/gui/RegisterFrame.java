package com.method.gui;

import com.method.service.UserService;
import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {

    private JTextField txtId;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnRegister;
    private JButton btnBatal;
    private UserService userService;

    public RegisterFrame() {
        userService = new UserService();

        setTitle("Register Penyewa Baru");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // Menggunakan 4 baris, 2 kolom untuk ID, Username, Password, dan Tombol
        setLayout(new GridLayout(4, 2, 10, 10));

        txtId = new JTextField();
        txtUsername = new JTextField();
        txtPassword = new JPasswordField();

        btnRegister = new JButton("Daftar");
        btnBatal = new JButton("Batal");

        // Susun komponen ke Layout
        add(new JLabel("  User ID (ex: USR01):"));
        add(txtId);

        add(new JLabel("  Username:"));
        add(txtUsername);

        add(new JLabel("  Password:"));
        add(txtPassword);

        add(btnBatal);
        add(btnRegister);

        // Aksi klik tombol daftar
        btnRegister.addActionListener(e -> prosesRegister());

        // Aksi klik tombol batal
        btnBatal.addActionListener(e -> dispose());

        setVisible(true);
    }

    private void prosesRegister() {
        String id = txtId.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        // Validasi input kosong
        if (id.isEmpty() || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Semua data field wajib diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Jalankan pendaftaran dengan role default 'PENYEWA'
        boolean sukses = userService.registerPenyewa(id, username, password, "PENYEWA");

        if (sukses) {
            JOptionPane.showMessageDialog(this, "Registrasi Berhasil! Silakan masuk menggunakan akun baru Anda.");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Registrasi Gagal! ID atau Username mungkin sudah terdaftar.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}