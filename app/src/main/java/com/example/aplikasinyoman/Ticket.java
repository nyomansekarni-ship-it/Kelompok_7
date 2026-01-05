package com.example.aplikasinyoman;

public class Ticket {
    private String ticketId;
    private String filmTitle;
    private String cinemaName;
    private String scheduleDate;
    private String scheduleTime;
    private String selectedSeats;
    private String totalPrice;
    private long timestamp;

    public Ticket(String ticketId, String filmTitle, String cinemaName,
                  String scheduleDate, String scheduleTime, String selectedSeats,
                  String totalPrice, long timestamp) {
        this.ticketId = ticketId;
        this.filmTitle = filmTitle;
        this.cinemaName = cinemaName;
        this.scheduleDate = scheduleDate;
        this.scheduleTime = scheduleTime;
        this.selectedSeats = selectedSeats;
        this.totalPrice = totalPrice;
        this.timestamp = timestamp;
    }

    // Getters
    public String getTicketId() { return ticketId; }
    public String getFilmTitle() { return filmTitle; }
    public String getCinemaName() { return cinemaName; }
    public String getScheduleDate() { return scheduleDate; }
    public String getScheduleTime() { return scheduleTime; }
    public String getSelectedSeats() { return selectedSeats; }
    public String getTotalPrice() { return totalPrice; }
    public long getTimestamp() { return timestamp; }
}