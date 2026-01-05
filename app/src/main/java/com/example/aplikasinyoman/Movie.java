package com.example.aplikasinyoman;

public class Movie {
    private int posterResId;
    private String title;
    private String ageRating;

    public Movie(int posterResId, String title, String ageRating) {
        this.posterResId = posterResId;
        this.title = title;
        this.ageRating = ageRating;
    }

    public int getPosterResId() {
        return posterResId;
    }

    public String getTitle() {
        return title;
    }

    public String getAgeRating() {
        return ageRating;
    }
}