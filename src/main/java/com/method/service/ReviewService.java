package com.method.service;

import com.method.config.DatabaseConnection;
import com.method.model.Review;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ReviewService {

public void addReview(Review review) {

    String sql =
            "INSERT INTO review "
            + "(review_id, property_id, penyewa_id, rating, comment) "
            + "VALUES (?, ?, ?, ?, ?)";

    try (

            Connection conn =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    conn.prepareStatement(sql)

    ) {

        ps.setString(
                1,
                review.getReviewId());

        ps.setString(
                2,
                review.getProperty()
                        .getPropertyId());

        ps.setString(
                3,
                review.getPenyewa()
                        .getUserId());

        ps.setInt(
                4,
                review.getRating());

        ps.setString(
                5,
                review.getComment());

        ps.executeUpdate();

        System.out.println(
                "Review berhasil disimpan ke database!");

    } catch (SQLException e) {

        e.printStackTrace();
    }
}

}
