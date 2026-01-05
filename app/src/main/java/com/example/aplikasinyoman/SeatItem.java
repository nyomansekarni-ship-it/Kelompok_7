package com.example.aplikasinyoman;

public class SeatItem {
    private String seatNumber;
    private SeatStatus status;

    public SeatItem(String seatNumber, SeatStatus status) {
        this.seatNumber = seatNumber;
        this.status = status;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public void setStatus(SeatStatus status) {
        this.status = status;
    }
}

enum SeatStatus {
    AVAILABLE,
    SELECTED,
    UNAVAILABLE
}