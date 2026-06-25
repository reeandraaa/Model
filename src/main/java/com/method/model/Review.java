package com.method.model;

import com.method.interfaces.Reviewable;

public class Review implements Reviewable {

    private String reviewId;
    private int rating;
    private String comment;

    private Property property;
    private Penyewa penyewa;

    public Review(
            String reviewId,
            int rating,
            String comment,
            Property property,
            Penyewa penyewa) {

        this.reviewId = reviewId;
        this.rating = rating;
        this.comment = comment;
        this.property = property;
        this.penyewa = penyewa;
    }

    @Override
    public void addReview() {

        System.out.println(
                "Review Ditambahkan");
    }

    @Override
    public void editReview() {

        System.out.println(
                "Review Diperbarui");
    }

    public String getReviewId() {
        return reviewId;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public Property getProperty() {
        return property;
    }

    public Penyewa getPenyewa() {
        return penyewa;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }
}