/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ACER NITRO5
 */
import com.method.gui.LoginFrame;
import javax.swing.SwingUtilities;

public class main {

    public static void main(String[] args) {

        /*
         * Menjalankan GUI pada Event Dispatch Thread (EDT)
         * agar Swing berjalan dengan aman.
         */
        SwingUtilities.invokeLater(() -> {

            // Menampilkan form login pertama kali
            new LoginFrame();

        });
    }
}