package com.example.aplikasinyoman;

import java.util.List;

public class CinemaScheduleItem {
    private String cinemaName;
    private String cinemaType; // XXI, CGV, CINÉPOLIS
    private String screenType; // 2D, REGULAR 2D, dll
    private String price;
    private List<String> schedules;

    public CinemaScheduleItem(String cinemaName, String cinemaType, String screenType,
                              String price, List<String> schedules) {
        this.cinemaName = cinemaName;
        this.cinemaType = cinemaType;
        this.screenType = screenType;
        this.price = price;
        this.schedules = schedules;
    }

    public String getCinemaName() {
        return cinemaName;
    }

    public String getCinemaType() {
        return cinemaType;
    }

    public String getScreenType() {
        return screenType;
    }

    public String getPrice() {
        return price;
    }

    public List<String> getSchedules() {
        return schedules;
    }
}