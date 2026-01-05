package com.example.aplikasinyoman;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class SeatSelectionActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvCinemaName, tvScheduleInfo;
    private TextView tvWarning, tvTotalPrice, tvSeatInfo;
    private Button btnOrderSummary;
    private RecyclerView rvSeats;
    private LinearLayout legendLayout;

    private SeatAdapter seatAdapter;
    private List<SeatItem> seatList;
    private List<SeatItem> selectedSeats;

    private String cinemaName;
    private String filmTitle;
    private String scheduleTime;
    private String scheduleDate;
    private String basePrice;
    private int pricePerSeat = 30000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seat_selection);

        getIntentData();
        initViews();
        setupSeats();
        setupRecyclerView();
        setupListeners();
        updatePriceDisplay();
    }

    private void getIntentData() {
        cinemaName = getIntent().getStringExtra("cinema_name");
        filmTitle = getIntent().getStringExtra("film_title");
        scheduleTime = getIntent().getStringExtra("schedule_time");
        scheduleDate = getIntent().getStringExtra("schedule_date");
        basePrice = getIntent().getStringExtra("price");

        // Parse price
        if (basePrice != null) {
            basePrice = basePrice.replace("Rp", "").replace(".", "").trim();
            try {
                if (basePrice.contains("-")) {
                    basePrice = basePrice.split("-")[0].trim();
                }
                pricePerSeat = Integer.parseInt(basePrice);
            } catch (NumberFormatException e) {
                pricePerSeat = 30000;
            }
        }
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvCinemaName = findViewById(R.id.tvCinemaName);
        tvScheduleInfo = findViewById(R.id.tvScheduleInfo);
        tvWarning = findViewById(R.id.tvWarning);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        tvSeatInfo = findViewById(R.id.tvSeatInfo);
        btnOrderSummary = findViewById(R.id.btnOrderSummary);
        rvSeats = findViewById(R.id.rvSeats);

        tvCinemaName.setText(cinemaName);
        tvScheduleInfo.setText(scheduleDate + " | " + scheduleTime);

        selectedSeats = new ArrayList<>();
    }

    private void setupSeats() {
        seatList = new ArrayList<>();

        // Rows A-L, Columns 1-16
        String[] rows = {"A", "B", "C", "D", "E", "F", "G", "H", "J", "K", "L"};
        int columns = 16;

        for (String row : rows) {
            for (int col = 1; col <= columns; col++) {
                String seatNumber = row + col;
                SeatStatus status = SeatStatus.AVAILABLE;

                // Set beberapa kursi sebagai tidak tersedia (contoh)
                if ((row.equals("A") && (col == 8 || col == 9 || col == 10)) ||
                        (row.equals("B") && (col == 8)) ||
                        (row.equals("D") && (col >= 8 && col <= 13)) ||
                        (row.equals("E") && (col >= 8 && col <= 13)) ||
                        (row.equals("F") && (col >= 8 && col <= 13)) ||
                        (row.equals("G") && (col >= 8 && col <= 13)) ||
                        (row.equals("H") && (col == 11 || col == 12 || col == 13))) {
                    status = SeatStatus.UNAVAILABLE;
                }

                seatList.add(new SeatItem(seatNumber, status));
            }
        }
    }

    private void setupRecyclerView() {
        seatAdapter = new SeatAdapter(seatList, new SeatAdapter.OnSeatClickListener() {
            @Override
            public void onSeatClick(SeatItem seat) {
                if (seat.getStatus() == SeatStatus.UNAVAILABLE) {
                    Toast.makeText(SeatSelectionActivity.this,
                            "Kursi tidak tersedia", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (seat.getStatus() == SeatStatus.SELECTED) {
                    seat.setStatus(SeatStatus.AVAILABLE);
                    selectedSeats.remove(seat);
                } else {
                    seat.setStatus(SeatStatus.SELECTED);
                    selectedSeats.add(seat);
                }

                seatAdapter.notifyDataSetChanged();
                updatePriceDisplay();
            }
        });

        GridLayoutManager layoutManager = new GridLayoutManager(this, 16);
        rvSeats.setLayoutManager(layoutManager);
        rvSeats.setAdapter(seatAdapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnOrderSummary.setOnClickListener(v -> {
            if (selectedSeats.isEmpty()) {
                Toast.makeText(this, "Pilih kursi terlebih dahulu", Toast.LENGTH_SHORT).show();
            } else {
                // Convert selected seats list to string
                StringBuilder seatsString = new StringBuilder();
                for (int i = 0; i < selectedSeats.size(); i++) {
                    seatsString.append(selectedSeats.get(i).getSeatNumber());
                    if (i < selectedSeats.size() - 1) {
                        seatsString.append(", ");
                    }
                }

                // Calculate total price
                int totalPrice = selectedSeats.size() * pricePerSeat;

                // Intent ke Order Summary
                Intent intent = new Intent(SeatSelectionActivity.this, OrderSummaryActivity.class);
                intent.putExtra("film_title", filmTitle);
                intent.putExtra("cinema_name", cinemaName);
                intent.putExtra("schedule_date", scheduleDate);
                intent.putExtra("schedule_time", scheduleTime);
                intent.putExtra("selected_seats", seatsString.toString());
                intent.putExtra("total_price", totalPrice);
                startActivity(intent);
            }
        });
    }


    private void updatePriceDisplay() {
        int totalPrice = selectedSeats.size() * pricePerSeat;
        tvTotalPrice.setText("Rp" + totalPrice);

        if (selectedSeats.isEmpty()) {
            tvSeatInfo.setText("-");
            btnOrderSummary.setEnabled(false);
            btnOrderSummary.setBackgroundColor(0xFF666666); // Abu-abu
        } else {
            StringBuilder seatNumbers = new StringBuilder();
            for (int i = 0; i < selectedSeats.size(); i++) {
                seatNumbers.append(selectedSeats.get(i).getSeatNumber());
                if (i < selectedSeats.size() - 1) {
                    seatNumbers.append(", ");
                }
            }
            tvSeatInfo.setText(seatNumbers.toString());
            btnOrderSummary.setEnabled(true);
            btnOrderSummary.setBackgroundColor(0xFF4CAF50); // Hijau
        }
    }
}