package com.method.gui;

import com.method.model.Penyewa;
import com.method.model.Property;
import com.method.service.BookingService;
import com.method.service.PropertyService;
import com.method.service.UserService;  

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class BookingForm extends JFrame {
 

private Penyewa penyewa;

private JList<Property> propertyList;

private DefaultListModel<Property> listModel;

private JButton btnBooking;

private PropertyService propertyService;

private BookingService bookingService;

public BookingForm(Penyewa penyewa) {

    this.penyewa = penyewa;

    propertyService =
            new PropertyService();

    bookingService =
            new BookingService();

    setTitle("Booking Kos");

    setSize(600, 400);

    setLocationRelativeTo(null);

    setDefaultCloseOperation(
            JFrame.DISPOSE_ON_CLOSE);

    setLayout(new BorderLayout());

    JLabel titleLabel =
            new JLabel(
                    "Daftar Kos Tersedia",
                    SwingConstants.CENTER);

    add(titleLabel,
            BorderLayout.NORTH);

    listModel =
            new DefaultListModel<>();

    propertyList =
            new JList<>(listModel);

    JScrollPane scrollPane =
            new JScrollPane(propertyList);

    add(scrollPane,
            BorderLayout.CENTER);

    btnBooking =
            new JButton("Booking");

    add(btnBooking,
            BorderLayout.SOUTH);

    loadProperties();

    btnBooking.addActionListener(e -> {

        Property selectedProperty =
                propertyList.getSelectedValue();

        if (selectedProperty == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pilih kos terlebih dahulu!");

            return;
        }

        try {
            
            // 2. MODIFIKASI: Cek & sinkronkan status booking di database terlebih dahulu 
            // agar memori Java 'penyewa' tahu kalau booking lamanya sudah dicancel pemilik.
            UserService userService = new UserService();
            userService.refreshBookingStatus(penyewa);

            bookingService.createBooking(
                    penyewa,
                    selectedProperty);

            JOptionPane.showMessageDialog(
                    this,
                    "Booking berhasil untuk "
                    + selectedProperty.getPropertyName());
            dispose();

            loadProperties();

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage());
        }
    });

    setVisible(true);
}

private void loadProperties() {

    listModel.clear();

    List<Property> properties =
            propertyService.getAllProperties();

    for (Property property : properties) {

        if (property.isAvailable()) {

            listModel.addElement(property);
        }
    }
}

}