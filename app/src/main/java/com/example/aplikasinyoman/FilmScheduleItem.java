package com.example.aplikasinyoman;

import java.util.List;

public class FilmScheduleItem {
    private String title;
    private String genre;
    private String duration;
    private String director;
    private String rating;
    private String price;
    private List<String> schedules;
    private String format; // 2D, 3D, IMAX
    private int posterResId;

    public FilmScheduleItem(String title, String genre, String duration, String director,
                            String rating, String price, List<String> schedules,
                            String format, int posterResId) {
        this.title = title;
        this.genre = genre;
        this.duration = duration;
        this.director = director;
        this.rating = rating;
        this.price = price;
        this.schedules = schedules;
        this.format = format;
        this.posterResId = posterResId;
    }

    // Getters
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public String getDuration() { return duration; }
    public String getDirector() { return director; }
    public String getRating() { return rating; }
    public String getPrice() { return price; }
    public List<String> getSchedules() { return schedules; }
    public String getFormat() { return format; }
    public int getPosterResId() { return posterResId; }

    // Tambahkan method ini untuk compatibility dengan adapter
    public String getScreenType() {
        return format;
    }
}