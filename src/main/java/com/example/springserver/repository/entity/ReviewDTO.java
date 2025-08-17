package com.example.springserver.repository.entity;

public class ReviewDTO {

    private Long clinicId;
    private Long userId;
    private String comment;
    private Double rating;


    public ReviewDTO() {}

    public ReviewDTO(Long clinicId, Long userId, String comment, Double rating) {
        this.clinicId = clinicId;
        this.userId = userId;
        this.comment = comment;
        this.rating = rating;
    }


    public Long getClinicId() {
        return clinicId;
    }

    public void setClinicId(Long clinicId) {
        this.clinicId = clinicId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    @Override
    public String toString() {
        return "ReviewDTO{" +
                "clinicId=" + clinicId +
                ", userId=" + userId +
                ", comment='" + comment + '\'' +
                ", rating=" + rating +
                '}';
    }
}
