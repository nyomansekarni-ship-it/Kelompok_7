package com.example.aplikasinyoman;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class FilmDetailActivity extends AppCompatActivity {

    private ImageView ivPoster, btnBack, btnShare;
    private TextView tvTitle, tvGenre, tvDuration, tvDirector, tvRating;
    private TextView tvRatingScore, tvVoteCount, tvWatchlistCount;
    private Button btnWatchlist, btnTrailer;
    private RecyclerView rvScheduleDates, rvCinemaSchedules;

    private String filmTitle;
    private String filmGenre;
    private String filmDuration;
    private String filmDirector;
    private String filmRating;
    private int filmPoster;

    private DateScheduleAdapter dateAdapter;
    private CinemaScheduleAdapter cinemaAdapter;
    private List<String> dateList;
    private List<CinemaScheduleItem> cinemaScheduleList;
    private String selectedDate = "24 Des";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_film_detail);

        initViews();
        getIntentData();
        setupRecyclerViews();
        setupListeners();
        loadCinemaSchedules();
    }

    private void initViews() {
        ivPoster = findViewById(R.id.ivPoster);
        btnBack = findViewById(R.id.btnBack);
        btnShare = findViewById(R.id.btnShare);
        tvTitle = findViewById(R.id.tvTitle);
        tvGenre = findViewById(R.id.tvGenre);
        tvDuration = findViewById(R.id.tvDuration);
        tvDirector = findViewById(R.id.tvDirector);
        tvRating = findViewById(R.id.tvRating);
        tvRatingScore = findViewById(R.id.tvRatingScore);
        tvVoteCount = findViewById(R.id.tvVoteCount);
        tvWatchlistCount = findViewById(R.id.tvWatchlistCount);
        btnWatchlist = findViewById(R.id.btnWatchlist);
        btnTrailer = findViewById(R.id.btnTrailer);
        rvScheduleDates = findViewById(R.id.rvScheduleDates);
        rvCinemaSchedules = findViewById(R.id.rvCinemaSchedules);
    }

    private void getIntentData() {
        Intent intent = getIntent();
        filmTitle = intent.getStringExtra("film_title");
        filmGenre = intent.getStringExtra("film_genre");
        filmDuration = intent.getStringExtra("film_duration");
        filmDirector = intent.getStringExtra("film_director");
        filmRating = intent.getStringExtra("film_rating");
        filmPoster = intent.getIntExtra("film_poster", R.drawable.poster1);

        // Set data ke views
        ivPoster.setImageResource(filmPoster);
        tvTitle.setText(filmTitle);
        tvGenre.setText("Genre\n" + filmGenre);
        tvDuration.setText("Durasi\n" + filmDuration);
        tvDirector.setText("Sutradara\n" + filmDirector);
        tvRating.setText("Rating Usia\n" + filmRating);

        // Set dummy rating data
        tvRatingScore.setText("9.9 ★★★★★");
        tvVoteCount.setText("99.299 Vote ▸");
        tvWatchlistCount.setText("62.341 Orang");
    }

    private void setupRecyclerViews() {
        // Setup horizontal date selector
        dateList = new ArrayList<>();
        dateList.add("24 Des");
        dateList.add("25 Des");
        dateList.add("26 Des");
        dateList.add("27 Des");
        dateList.add("28 Des");

        dateAdapter = new DateScheduleAdapter(dateList, selectedDate, new DateScheduleAdapter.OnDateClickListener() {
            @Override
            public void onDateClick(String date) {
                selectedDate = date;
                dateAdapter.setSelectedDate(date);
                loadCinemaSchedules();
            }
        });

        LinearLayoutManager dateLayoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        rvScheduleDates.setLayoutManager(dateLayoutManager);
        rvScheduleDates.setAdapter(dateAdapter);

        // Setup cinema schedules
        cinemaScheduleList = new ArrayList<>();
        cinemaAdapter = new CinemaScheduleAdapter(cinemaScheduleList, new CinemaScheduleAdapter.OnScheduleClickListener() {
            @Override
            public void onScheduleClick(CinemaScheduleItem cinema, String time) {
                // Navigate to seat selection
                Intent intent = new Intent(FilmDetailActivity.this, SeatSelectionActivity.class);
                intent.putExtra("cinema_name", cinema.getCinemaName());
                intent.putExtra("film_title", filmTitle);
                intent.putExtra("schedule_time", time);
                intent.putExtra("schedule_date", selectedDate);
                intent.putExtra("price", cinema.getPrice());
                startActivity(intent);
            }
        });

        rvCinemaSchedules.setLayoutManager(new LinearLayoutManager(this));
        rvCinemaSchedules.setAdapter(cinemaAdapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnShare.setOnClickListener(v -> {
            Toast.makeText(this, "Share film", Toast.LENGTH_SHORT).show();
        });

        btnWatchlist.setOnClickListener(v -> {
            Toast.makeText(this, "Ditambahkan ke watchlist", Toast.LENGTH_SHORT).show();
        });

        btnTrailer.setOnClickListener(v -> {
            Toast.makeText(this, "Memutar trailer...", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadCinemaSchedules() {
        cinemaScheduleList.clear();

        // Cinema 1: INTERNASIONAL
        List<String> schedule1 = new ArrayList<>();
        schedule1.add("11:50");
        schedule1.add("14:05");
        schedule1.add("16:20");
        schedule1.add("18:35");
        schedule1.add("20:50");
        cinemaScheduleList.add(new CinemaScheduleItem(
                "INTERNASIONAL",
                "XXI",
                "2D",
                "Rp30.000",
                schedule1
        ));

        // Cinema 2: OPI MALL XXI
        List<String> schedule2 = new ArrayList<>();
        schedule2.add("12:05");
        schedule2.add("14:20");
        schedule2.add("16:35");
        schedule2.add("18:50");
        schedule2.add("21:05");
        cinemaScheduleList.add(new CinemaScheduleItem(
                "OPI MALL XXI",
                "XXI",
                "2D",
                "Rp40.000",
                schedule2
        ));

        // Cinema 3: PALEMBANG ICON CINEPOLIS
        List<String> schedule3 = new ArrayList<>();
        schedule3.add("11:30");
        schedule3.add("14:00");
        schedule3.add("16:30");
        schedule3.add("19:00");
        cinemaScheduleList.add(new CinemaScheduleItem(
                "PALEMBANG ICON CINEPOLIS",
                "CINÉPOLIS",
                "REGULAR 2D",
                "Rp45.000",
                schedule3
        ));

        // Cinema 4: PALEMBANG SQUARE XXI
        List<String> schedule4 = new ArrayList<>();
        schedule4.add("12:00");
        schedule4.add("14:15");
        schedule4.add("16:30");
        schedule4.add("18:45");
        schedule4.add("21:00");
        cinemaScheduleList.add(new CinemaScheduleItem(
                "PALEMBANG SQUARE XXI",
                "XXI",
                "2D",
                "Rp40.000",
                schedule4
        ));

        // Cinema 5: PIM XXI PALEMBANG
        List<String> schedule5 = new ArrayList<>();
        schedule5.add("16:10");
        schedule5.add("20:30");
        cinemaScheduleList.add(new CinemaScheduleItem(
                "PIM XXI PALEMBANG",
                "XXI",
                "2D",
                "Rp45.000",
                schedule5
        ));

        // Cinema 6: PTC MALL CGV
        List<String> schedule6 = new ArrayList<>();
        schedule6.add("15:25");
        schedule6.add("20:05");
        cinemaScheduleList.add(new CinemaScheduleItem(
                "PTC MALL CGV",
                "CGV",
                "REGULAR 2D",
                "Rp47.000 - Rp52.000",
                schedule6
        ));

        cinemaAdapter.notifyDataSetChanged();
    }
}