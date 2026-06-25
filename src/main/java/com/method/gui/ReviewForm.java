package com.method.gui;

import com.method.model.Property;
import com.method.model.Penyewa;
import com.method.model.Review;
import com.method.service.PropertyService;
import com.method.service.ReviewService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ReviewForm extends JFrame {

    private JComboBox<Property> cmbProperty;

    private JComboBox<Integer> cmbRating;

    private JTextArea txtComment;

    private JButton btnSubmit;

    private Penyewa penyewa;

    public ReviewForm(Penyewa penyewa) {

        this.penyewa = penyewa;

        setTitle("Review Kos");

        setSize(500,350);

        setLayout(new BorderLayout());

        cmbProperty =
                new JComboBox<>();

        PropertyService service =
                new PropertyService();

        List<Property> properties =
                service.getAllProperties();

        for(Property p : properties) {

            cmbProperty.addItem(p);
        }

        JPanel topPanel =
                new JPanel(new GridLayout(2,1));

        topPanel.add(cmbProperty);

        cmbRating =
                new JComboBox<>(
                        new Integer[]{
                                1,2,3,4,5
                        });

        topPanel.add(cmbRating);

        add(topPanel,
                BorderLayout.NORTH);

        txtComment =
                new JTextArea();

        add(
                new JScrollPane(txtComment),
                BorderLayout.CENTER
        );

        btnSubmit =
                new JButton(
                        "Submit Review"
                );

        add(btnSubmit,
                BorderLayout.SOUTH);

        btnSubmit.addActionListener(e -> {

            Property property =
                    (Property)
                            cmbProperty.getSelectedItem();

            int rating =
                    (Integer)
                            cmbRating.getSelectedItem();

            String comment =
                    txtComment.getText();

            String reviewId =
                "RV"
                + String.format("%03d",
                (int)(Math.random() * 100));

            Review review =
                    new Review(
                            reviewId,
                            rating,
                            comment,
                            property,
                            penyewa
                    );

            ReviewService reviewService = new ReviewService();

reviewService.addReview(review);

            JOptionPane.showMessageDialog(
                    this,
                    "Review berhasil disimpan!"
            );
            dispose();

            txtComment.setText("");
        });

        setVisible(true);
    }
}