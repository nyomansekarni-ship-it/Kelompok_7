package com.example.aplikasinyoman;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.HashSet;
import java.util.Set;

public class OrderSummaryActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvFilmTitle, tvCinemaName, tvScheduleDate, tvScheduleTime;
    private TextView tvSelectedSeats, tvTotalPrice;
    private Button btnConfirmPayment;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_summary);

        initViews();
        getIntentData();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvFilmTitle = findViewById(R.id.tvFilmTitle);
        tvCinemaName = findViewById(R.id.tvCinemaName);
        tvScheduleDate = findViewById(R.id.tvScheduleDate);
        tvScheduleTime = findViewById(R.id.tvScheduleTime);
        tvSelectedSeats = findViewById(R.id.tvSelectedSeats);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        btnConfirmPayment = findViewById(R.id.btnConfirmPayment);
    }

    private void getIntentData() {
        Intent intent = getIntent();
        String filmTitle = intent.getStringExtra("film_title");
        String cinemaName = intent.getStringExtra("cinema_name");
        String scheduleDate = intent.getStringExtra("schedule_date");
        String scheduleTime = intent.getStringExtra("schedule_time");
        String selectedSeats = intent.getStringExtra("selected_seats");
        int totalPrice = intent.getIntExtra("total_price", 0);

        tvFilmTitle.setText(filmTitle);
        tvCinemaName.setText(cinemaName);
        tvScheduleDate.setText(scheduleDate);
        tvScheduleTime.setText(scheduleTime);
        tvSelectedSeats.setText(selectedSeats);
        tvTotalPrice.setText("Rp" + totalPrice);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnConfirmPayment.setOnClickListener(v -> {
            // Simpan tiket ke SharedPreferences
            saveTicket();

            Toast.makeText(this, "Pembayaran berhasil!", Toast.LENGTH_SHORT).show();

            // Kembali ke home dan langsung buka tab Tiket
            Intent intent = new Intent(OrderSummaryActivity.this, HomeActivity.class);
            intent.putExtra("open_tab", "tiket");
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void saveTicket() {
        SharedPreferences prefs = getSharedPreferences("tickets_prefs", MODE_PRIVATE);

        // Get existing tickets
        Set<String> existingTickets = prefs.getStringSet("ticket_list", new HashSet<>());
        Set<String> updatedTickets = new HashSet<>(existingTickets);

        // Create ticket ID
        String ticketId = "TICKET_" + System.currentTimeMillis();
        updatedTickets.add(ticketId);

        // Save ticket details
        SharedPreferences.Editor editor = prefs.edit();
        editor.putStringSet("ticket_list", updatedTickets);
        editor.putString(ticketId + "_film", tvFilmTitle.getText().toString());
        editor.putString(ticketId + "_cinema", tvCinemaName.getText().toString());
        editor.putString(ticketId + "_date", tvScheduleDate.getText().toString());
        editor.putString(ticketId + "_time", tvScheduleTime.getText().toString());
        editor.putString(ticketId + "_seats", tvSelectedSeats.getText().toString());
        editor.putString(ticketId + "_price", tvTotalPrice.getText().toString());
        editor.putLong(ticketId + "_timestamp", System.currentTimeMillis());
        editor.apply();
    }
}