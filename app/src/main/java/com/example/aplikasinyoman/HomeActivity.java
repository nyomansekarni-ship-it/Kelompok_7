package com.example.aplikasinyoman;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class HomeActivity extends AppCompatActivity {

    private ViewPager2 bannerViewPager;
    private LinearLayout bannerIndicator;
    private RecyclerView rvNowPlaying, rvComingSoon, rvTickets;
    private TextView tvLocation;
    private CardView btnProfile;
    private LinearLayout navHome, navBioskop, navProfile, navTiket;

    // Content containers
    private LinearLayout contentHome, contentTiket, contentProfile;

    // Profile views
    private TextView tvProfileName, tvProfileEmail, tvProfileUsername, tvProfilePhone;
    private CardView btnLogout;

    private BannerAdapter bannerAdapter;
    private MovieAdapter nowPlayingAdapter, comingSoonAdapter;
    private TicketAdapter ticketAdapter;
    private Handler bannerHandler = new Handler();
    private int currentBannerPosition = 0;

    private SharedPreferences sharedPreferences;
    private List<Ticket> ticketList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        sharedPreferences = getSharedPreferences("TixIdPrefs", MODE_PRIVATE);
        ticketList = new ArrayList<>();

        initViews();
        setupBanner();
        setupMovies();
        setupListeners();
        loadTickets();
        loadProfileData();

        // Check if need to open tiket tab
        String openTab = getIntent().getStringExtra("open_tab");
        if ("tiket".equals(openTab)) {
            showTiketTab();
        }

        // Auto slide banner
        startBannerAutoSlide();
    }

    private void initViews() {
        bannerViewPager = findViewById(R.id.bannerViewPager);
        bannerIndicator = findViewById(R.id.bannerIndicator);
        rvNowPlaying = findViewById(R.id.rvNowPlaying);
        rvComingSoon = findViewById(R.id.rvComingSoon);
        tvLocation = findViewById(R.id.tvLocation);
        btnProfile = findViewById(R.id.btnProfile);

        navHome = findViewById(R.id.navHome);
        navBioskop = findViewById(R.id.navBioskop);
        navProfile = findViewById(R.id.navProfile);
        navTiket = findViewById(R.id.navTiket);

        contentHome = findViewById(R.id.contentHome);
        contentTiket = findViewById(R.id.contentTiket);
        contentProfile = findViewById(R.id.contentProfile);
        rvTickets = findViewById(R.id.rvTickets);

        // Profile views
        tvProfileName = findViewById(R.id.tvProfileName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvProfileUsername = findViewById(R.id.tvProfileUsername);
        tvProfilePhone = findViewById(R.id.tvProfilePhone);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void setupBanner() {
        List<Integer> bannerImages = new ArrayList<>();
        bannerImages.add(R.drawable.banner1);
        bannerImages.add(R.drawable.banner2);
        bannerImages.add(R.drawable.banner3);
        bannerImages.add(R.drawable.banner4);
        bannerImages.add(R.drawable.banner5);

        bannerAdapter = new BannerAdapter(bannerImages);
        bannerViewPager.setAdapter(bannerAdapter);

        setupBannerIndicator(bannerImages.size());
        updateBannerIndicator(0);

        bannerViewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                currentBannerPosition = position;
                updateBannerIndicator(position);
            }
        });
    }

    private void setupBannerIndicator(int count) {
        ImageView[] indicators = new ImageView[count];
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(8, 0, 8, 0);

        for (int i = 0; i < indicators.length; i++) {
            indicators[i] = new ImageView(this);
            indicators[i].setImageDrawable(getResources().getDrawable(R.drawable.bg_indicator_inactive));
            indicators[i].setLayoutParams(params);
            bannerIndicator.addView(indicators[i]);
        }
    }

    private void updateBannerIndicator(int position) {
        int childCount = bannerIndicator.getChildCount();
        for (int i = 0; i < childCount; i++) {
            ImageView indicator = (ImageView) bannerIndicator.getChildAt(i);
            if (i == position) {
                indicator.setImageDrawable(getResources().getDrawable(R.drawable.bg_indicator_active));
            } else {
                indicator.setImageDrawable(getResources().getDrawable(R.drawable.bg_indicator_inactive));
            }
        }
    }

    private void startBannerAutoSlide() {
        bannerHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                int nextPosition = (currentBannerPosition + 1) % bannerAdapter.getItemCount();
                bannerViewPager.setCurrentItem(nextPosition, true);
                bannerHandler.postDelayed(this, 3000);
            }
        }, 3000);
    }

    private void setupMovies() {
        List<Movie> nowPlayingMovies = new ArrayList<>();
        nowPlayingMovies.add(new Movie(R.drawable.poster1, "Film Action 1", "13+"));
        nowPlayingMovies.add(new Movie(R.drawable.poster2, "Film Horror 2", "17+"));
        nowPlayingMovies.add(new Movie(R.drawable.poster3, "Film Drama 3", "13+"));
        nowPlayingMovies.add(new Movie(R.drawable.poster4, "Film Komedi 4", "SU"));
        nowPlayingMovies.add(new Movie(R.drawable.poster5, "Film Sci-Fi 5", "13+"));

        nowPlayingAdapter = new MovieAdapter(nowPlayingMovies, movie ->
                Toast.makeText(HomeActivity.this, "Klik: " + movie.getTitle(), Toast.LENGTH_SHORT).show()
        );

        rvNowPlaying.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvNowPlaying.setAdapter(nowPlayingAdapter);

        List<Movie> comingSoonMovies = new ArrayList<>();
        comingSoonMovies.add(new Movie(R.drawable.poster6, "Film Coming 1", "13+"));
        comingSoonMovies.add(new Movie(R.drawable.poster7, "Film Coming 2", "17+"));
        comingSoonMovies.add(new Movie(R.drawable.poster8, "Film Coming 3", "13+"));
        comingSoonMovies.add(new Movie(R.drawable.poster9, "Film Coming 4", "SU"));
        comingSoonMovies.add(new Movie(R.drawable.poster10, "Film Coming 5", "13+"));

        comingSoonAdapter = new MovieAdapter(comingSoonMovies, movie ->
                Toast.makeText(HomeActivity.this, "Klik: " + movie.getTitle(), Toast.LENGTH_SHORT).show()
        );

        rvComingSoon.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvComingSoon.setAdapter(comingSoonAdapter);
    }

    private void loadTickets() {
        ticketList.clear();
        SharedPreferences prefs = getSharedPreferences("tickets_prefs", MODE_PRIVATE);
        Set<String> ticketIds = prefs.getStringSet("ticket_list", new HashSet<>());

        for (String ticketId : ticketIds) {
            String film = prefs.getString(ticketId + "_film", "");
            String cinema = prefs.getString(ticketId + "_cinema", "");
            String date = prefs.getString(ticketId + "_date", "");
            String time = prefs.getString(ticketId + "_time", "");
            String seats = prefs.getString(ticketId + "_seats", "");
            String price = prefs.getString(ticketId + "_price", "");
            long timestamp = prefs.getLong(ticketId + "_timestamp", 0);

            ticketList.add(new Ticket(ticketId, film, cinema, date, time, seats, price, timestamp));
        }

        ticketAdapter = new TicketAdapter(ticketList);
        rvTickets.setLayoutManager(new LinearLayoutManager(this));
        rvTickets.setAdapter(ticketAdapter);
    }

    private void loadProfileData() {
        // Ambil data user dari SharedPreferences
        String name = sharedPreferences.getString("user_name", "User");
        String email = sharedPreferences.getString("user_email", "");
        String username = sharedPreferences.getString("user_username", "");
        String phone = sharedPreferences.getString("user_phone", "");

        // Set data ke TextView
        tvProfileName.setText(name);
        tvProfileEmail.setText(email.isEmpty() ? "-" : email);
        tvProfileUsername.setText(username.isEmpty() ? name : username);
        tvProfilePhone.setText(phone.isEmpty() ? "-" : phone);
    }

    private void setupListeners() {
        btnProfile.setOnClickListener(v -> showProfileTab());

        navHome.setOnClickListener(v -> showHomeTab());

        navBioskop.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, BioskopActivity.class);
            startActivity(intent);
        });

        navProfile.setOnClickListener(v -> showProfileTab());

        navTiket.setOnClickListener(v -> showTiketTab());

        // Riwayat Tiket - Langsung ke tab Tiket
        findViewById(R.id.btnRiwayatTiket).setOnClickListener(v -> showTiketTab());

        btnLogout.setOnClickListener(v -> {
            // Hapus semua session login
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();

            // Kembali ke login
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void showHomeTab() {
        contentHome.setVisibility(View.VISIBLE);
        contentTiket.setVisibility(View.GONE);
        contentProfile.setVisibility(View.GONE);
        updateNavigation(navHome);
    }

    private void showTiketTab() {
        contentHome.setVisibility(View.GONE);
        contentTiket.setVisibility(View.VISIBLE);
        contentProfile.setVisibility(View.GONE);
        loadTickets();
        updateNavigation(navTiket);
    }

    private void showProfileTab() {
        contentHome.setVisibility(View.GONE);
        contentTiket.setVisibility(View.GONE);
        contentProfile.setVisibility(View.VISIBLE);
        loadProfileData();
        updateNavigation(navProfile);
    }

    private void updateNavigation(LinearLayout selectedNav) {
        // Reset semua warna
        resetNavColor(navHome);
        resetNavColor(navBioskop);
        resetNavColor(navTiket);
        resetNavColor(navProfile);

        // Set warna untuk nav yang dipilih
        setNavSelected(selectedNav);
    }

    private void resetNavColor(LinearLayout nav) {
        ImageView icon = (ImageView) nav.getChildAt(0);
        TextView text = (TextView) nav.getChildAt(1);
        icon.setColorFilter(getResources().getColor(android.R.color.darker_gray));
        text.setTextColor(getResources().getColor(android.R.color.darker_gray));
    }

    private void setNavSelected(LinearLayout nav) {
        ImageView icon = (ImageView) nav.getChildAt(0);
        TextView text = (TextView) nav.getChildAt(1);
        icon.setColorFilter(getResources().getColor(android.R.color.holo_red_light));
        text.setTextColor(getResources().getColor(android.R.color.holo_red_light));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTickets();
        loadProfileData();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        bannerHandler.removeCallbacksAndMessages(null);
    }
}