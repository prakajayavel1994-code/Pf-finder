package com.pgfinder.model;

import jakarta.persistence.*;

@Entity
@Table(name = "reviews")
public class Review {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int rating;
    private String comment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pg_id", nullable = false)
    private PGProperty pgProperty;

    public Review() {}

    public Review(int rating, String comment, User student, PGProperty pgProperty) {
        this.rating = rating;
        this.comment = comment;
        this.student = student;
        this.pgProperty = pgProperty;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }
    public PGProperty getPgProperty() { return pgProperty; }
    public void setPgProperty(PGProperty pgProperty) { this.pgProperty = pgProperty; }
}
