package com.method.gui;

import com.method.model.User;
import com.method.model.Penyewa;
import com.method.model.Pemilik;

import com.method.service.UserService;
import com.method.exception.AuthenticationException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnRegister; // <-- Ditambahkan variabel tombol register baru

    private UserService userService;

    public LoginFrame() {
        userService = new UserService();
        setupUI();
    }

    private void setupUI() {
        // 1. Set Look and Feel agar mengikuti tema sistem operasi bawaan (Windows/Mac)
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Pengaturan dasar frame
        setTitle("Kos Finder Login");
        setSize(400, 350); // <-- Tinggi sedikit disesuaikan dari 300 ke 350 agar muat tombol register baru di bawahnya
        setLocationRelativeTo(null); // Membuat window muncul di tengah layar
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false); // Mengunci ukuran window agar desain tidak rusak ditarik

        // 2. Membuat Panel utama dengan padding (jarak dari tepi tepi window)
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        mainPanel.setBackground(Color.WHITE); // Latar belakang putih agar bersih

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10); // Jarak antar komponen (Atas, Kiri, Bawah, Kanan)

        // 3. Menambahkan Judul Form
        JLabel lblTitle = new JLabel("Masuk ke Kos Finder", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(new Color(50, 50, 50));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2; // Mengambil 2 kolom agar berada di tengah
        gbc.insets = new Insets(0, 0, 20, 0); // Jarak ekstra di bawah judul
        mainPanel.add(lblTitle, gbc);

        // Kembalikan insets ke normal untuk komponen form
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridwidth = 1;

        // --- Baris 1: Username ---
        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 1;
        mainPanel.add(lblUsername, gbc);

        txtUsername = new JTextField(15); // Panjang karakter
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1;
        gbc.gridy = 1;
        mainPanel.add(txtUsername, gbc);

        // --- Baris 2: Password ---
        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(lblPassword, gbc);

        txtPassword = new JPasswordField(15);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        gbc.gridx = 1;
        gbc.gridy = 2;
        mainPanel.add(txtPassword, gbc);

        // --- Baris 3: Tombol Login ---
        btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogin.setBackground(Color.WHITE); // Warna biru cerah (Dodger Blue)
        btnLogin.setForeground(Color.BLACK); // Teks tombol hitam
        btnLogin.setFocusPainted(false); // Menghilangkan garis titik-titik saat di-klik
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR)); // Kursor berubah jadi tangan saat di-hover

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2; // Tombol membentang di bawah
        gbc.insets = new Insets(20, 10, 0, 10); // Jarak ekstra di atas tombol
        mainPanel.add(btnLogin, gbc);

        // --- Baris 4: Tombol Register (Diselipkan tanpa mengubah struktur atas) ---
        btnRegister = new JButton("Belum punya akun? Daftar Sekarang");
        btnRegister.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnRegister.setContentAreaFilled(false); // Transparan agar terlihat seperti link text
        btnRegister.setBorderPainted(false); // Tanpa border kotak kaku
        btnRegister.setForeground(Color.BLACK); // Warna teks disamakan dengan tema biru Anda
        btnRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));

        gbc.gridx = 0;
        gbc.gridy = 4; // Baris baru di bawah tombol login
        gbc.gridwidth = 2;
        gbc.insets = new Insets(10, 10, 0, 10); // Jarak tipis di atas link register
        mainPanel.add(btnRegister, gbc);

        // Menambahkan Action Listeners
        btnLogin.addActionListener(e -> login());
        btnRegister.addActionListener(e -> new RegisterFrame()); // Membuka frame register

        // Masukkan panel utama ke dalam Frame
        add(mainPanel);
        setVisible(true);
    }

    private void login() {
        // .trim() digunakan untuk menghapus spasi tidak sengaja di awal/akhir
        String username = txtUsername.getText().trim();
        String password = String.valueOf(txtPassword.getPassword()).trim();
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password tidak boleh kosong!");
            return;
        }
        
        try {
            User user = userService.login(username, password);

            if(user instanceof Pemilik) {
                new DashboardPemilik();
            }
            else if(user instanceof Penyewa) {
                // Refresh status data booking aktif di database terlebih dahulu sebelum masuk dashboard
                userService.refreshBookingStatus((Penyewa) user);
                new DashboardPenyewa((Penyewa) user);
            }

            dispose();

        } catch(AuthenticationException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}