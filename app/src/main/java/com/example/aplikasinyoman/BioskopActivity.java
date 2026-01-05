package com.example.aplikasinyoman;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BioskopActivity extends AppCompatActivity {

    // Views untuk list bioskop
    private EditText searchBar;
    private TextView tvLocation, btnBack;
    private RecyclerView rvBioskop;
    private View layoutListBioskop;
    private View layoutDetailBioskop;
    private BioskopAdapter bioskopAdapter;
    private List<BioskopItem> bioskopList;
    private List<BioskopItem> filteredList;
    private String selectedCity = "PALEMBANG";

    // Views untuk detail bioskop
    private TextView tvBioskopName, tvBioskopAddress, tvBioskopPhone, btnFavorit;
    private RecyclerView rvFilms;
    private FilmScheduleAdapter filmAdapter;
    private List<FilmScheduleItem> filmList;
    private boolean isFavorite = false;
    private BioskopItem selectedBioskop;

    private LinearLayout navHome, navBioskop, navFun, navTiket;
    private Map<String, List<BioskopItem>> cityBioskopMap;
    private ActivityResultLauncher<Intent> selectCityLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bioskop);

        // Handle tombol back dengan cara baru
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (layoutDetailBioskop != null && layoutDetailBioskop.getVisibility() == View.VISIBLE) {
                    showListBioskop();
                } else {
                    finish();
                }
            }
        });

        selectCityLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        String city = result.getData().getStringExtra("selected_city");
                        if (city != null) {
                            selectedCity = city;
                            tvLocation.setText(selectedCity);
                            loadBioskopByCity(selectedCity);
                            showListBioskop();
                        }
                    }
                });

        initViews();
        setupAllCityData();
        loadBioskopByCity(selectedCity);
        setupRecyclerView();
        setupListeners();
        showListBioskop();
    }

    private void initViews() {
        // List bioskop views
        searchBar = findViewById(R.id.searchBar);
        tvLocation = findViewById(R.id.tvLocation);
        btnBack = findViewById(R.id.btnBack);
        rvBioskop = findViewById(R.id.rvBioskop);
        layoutListBioskop = findViewById(R.id.layoutListBioskop);
        layoutDetailBioskop = findViewById(R.id.layoutDetailBioskop);

        // Detail bioskop views
        tvBioskopName = findViewById(R.id.tvBioskopName);
        tvBioskopAddress = findViewById(R.id.tvBioskopAddress);
        tvBioskopPhone = findViewById(R.id.tvBioskopPhone);
        btnFavorit = findViewById(R.id.btnFavorit);
        rvFilms = findViewById(R.id.rvFilms);

        // Bottom nav
        navHome = findViewById(R.id.navHome);
        navBioskop = findViewById(R.id.navBioskop);
        navFun = findViewById(R.id.navFun);
        navTiket = findViewById(R.id.navTiket);

        tvLocation.setText(selectedCity);
    }

    private void setupAllCityData() {
        cityBioskopMap = new HashMap<>();

        List<BioskopItem> palembangList = new ArrayList<>();
        palembangList.add(new BioskopItem("INTERNASIONAL", "Jl. Internasional Example"));
        palembangList.add(new BioskopItem("OPI MALL PREMIERE", "OPI Mall Lt. 3"));
        palembangList.add(new BioskopItem("OPI MALL XXI", "OPI Mall Lt. 2"));
        palembangList.add(new BioskopItem("PALEMBANG ICON CINEPOLIS", "Palembang Icon Mall"));
        palembangList.add(new BioskopItem("PALEMBANG SQUARE XXI", "Palembang Square"));
        palembangList.add(new BioskopItem("PIM PREMIERE PALEMBANG", "Palembang Indah Mall"));
        palembangList.add(new BioskopItem("PIM XXI PALEMBANG", "Palembang Indah Mall"));
        palembangList.add(new BioskopItem("PTC MALL CGV", "PTC Mall"));
        palembangList.add(new BioskopItem("SOCIAL MARKET CGV", "Social Market"));
        palembangList.add(new BioskopItem("TRANSMART PALEMBANG CGV", "Transmart Palembang"));
        cityBioskopMap.put("PALEMBANG", palembangList);

        List<BioskopItem> ambonList = new ArrayList<>();
        ambonList.add(new BioskopItem("AMBON CITY CENTER XXI", "Ambon City Center Mall"));
        ambonList.add(new BioskopItem("MARDIKA XXI", "Jl. Raya Pattimura"));
        cityBioskopMap.put("AMBON", ambonList);

        List<BioskopItem> baliList = new ArrayList<>();
        baliList.add(new BioskopItem("BEACHWALK XXI", "Beachwalk Shopping Center"));
        baliList.add(new BioskopItem("DENPASAR XXI", "Jl. Teuku Umar"));
        cityBioskopMap.put("BALI", baliList);
    }

    private void loadBioskopByCity(String city) {
        bioskopList = cityBioskopMap.get(city);
        if (bioskopList == null) {
            bioskopList = new ArrayList<>();
        }
        filteredList = new ArrayList<>(bioskopList);

        if (bioskopAdapter != null) {
            bioskopAdapter.updateData(filteredList);
        }
    }

    private void setupRecyclerView() {
        // Adapter untuk list bioskop
        bioskopAdapter = new BioskopAdapter(filteredList, new BioskopAdapter.OnBioskopClickListener() {
            @Override
            public void onBioskopClick(BioskopItem bioskop) {
                selectedBioskop = bioskop;
                showDetailBioskop(bioskop);
            }
        });

        rvBioskop.setLayoutManager(new LinearLayoutManager(this));
        rvBioskop.setAdapter(bioskopAdapter);

        // Adapter untuk list film
        filmList = new ArrayList<>();
        filmAdapter = new FilmScheduleAdapter(filmList, new FilmScheduleAdapter.OnScheduleClickListener() {
            @Override
            public void onScheduleClick(FilmScheduleItem film, String time) {
                // Navigasi ke SeatSelectionActivity
                Intent intent = new Intent(BioskopActivity.this, SeatSelectionActivity.class);
                intent.putExtra("film_title", film.getTitle());
                intent.putExtra("film_genre", film.getGenre());
                intent.putExtra("film_duration", film.getDuration());
                intent.putExtra("film_director", film.getDirector());
                intent.putExtra("film_rating", film.getRating());
                intent.putExtra("film_poster", film.getPosterResId());
                intent.putExtra("selected_time", time);
                intent.putExtra("bioskop_name", selectedBioskop != null ? selectedBioskop.getName() : "");
                startActivity(intent);
            }

            @Override
            public void onFilmClick(FilmScheduleItem film) {
                // Navigasi ke FilmDetailActivity
                Intent intent = new Intent(BioskopActivity.this, FilmDetailActivity.class);
                intent.putExtra("film_title", film.getTitle());
                intent.putExtra("film_genre", film.getGenre());
                intent.putExtra("film_duration", film.getDuration());
                intent.putExtra("film_director", film.getDirector());
                intent.putExtra("film_rating", film.getRating());
                intent.putExtra("film_poster", film.getPosterResId());
                startActivity(intent);
            }
        });

        rvFilms.setLayoutManager(new LinearLayoutManager(this));
        rvFilms.setAdapter(filmAdapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> {
            if (layoutDetailBioskop.getVisibility() == View.VISIBLE) {
                showListBioskop();
            } else {
                finish();
            }
        });

        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterBioskop(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        findViewById(R.id.locationSelector).setOnClickListener(v -> {
            Intent intent = new Intent(BioskopActivity.this, SelectCityActivity.class);
            selectCityLauncher.launch(intent);
        });

        btnFavorit.setOnClickListener(v -> {
            isFavorite = !isFavorite;
            if (isFavorite) {
                btnFavorit.setText("❤️ FAVORIT");
                Toast.makeText(this, "Ditambahkan ke favorit", Toast.LENGTH_SHORT).show();
            } else {
                btnFavorit.setText("🤍 FAVORIT");
                Toast.makeText(this, "Dihapus dari favorit", Toast.LENGTH_SHORT).show();
            }
        });

        navHome.setOnClickListener(v -> finish());
        navBioskop.setOnClickListener(v -> {});
        navFun.setOnClickListener(v -> Toast.makeText(this, "Nyoman Fun - Coming soon", Toast.LENGTH_SHORT).show());
        navTiket.setOnClickListener(v -> Toast.makeText(this, "Tiket Saya - Coming soon", Toast.LENGTH_SHORT).show());
    }

    private void filterBioskop(String query) {
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(bioskopList);
        } else {
            String lowerQuery = query.toLowerCase();
            for (BioskopItem item : bioskopList) {
                if (item.getName().toLowerCase().contains(lowerQuery) ||
                        item.getAddress().toLowerCase().contains(lowerQuery)) {
                    filteredList.add(item);
                }
            }
        }
        bioskopAdapter.notifyDataSetChanged();
    }

    private void showListBioskop() {
        layoutListBioskop.setVisibility(View.VISIBLE);
        layoutDetailBioskop.setVisibility(View.GONE);
        isFavorite = false;
    }

    private void showDetailBioskop(BioskopItem bioskop) {
        layoutListBioskop.setVisibility(View.GONE);
        layoutDetailBioskop.setVisibility(View.VISIBLE);

        // Set data bioskop
        tvBioskopName.setText(bioskop.getName());
        tvBioskopAddress.setText(bioskop.getAddress());
        tvBioskopPhone.setText("(0711)357766");
        btnFavorit.setText("🤍 FAVORIT");

        // Load film data
        loadFilmData();
        filmAdapter.notifyDataSetChanged();
    }

    private void loadFilmData() {
        filmList.clear();

        // Film 1: AGAK LAEN
        List<String> agakLaenSchedule = new ArrayList<>();
        agakLaenSchedule.add("11:50");
        agakLaenSchedule.add("14:05");
        agakLaenSchedule.add("16:20");
        agakLaenSchedule.add("18:35");
        agakLaenSchedule.add("20:50");

        filmList.add(new FilmScheduleItem(
                "AGAK LAEN: MENYALA PANTIKU!",
                "Drama",
                "1j 59m",
                "Muhadkly Acho",
                "R 13+",
                "Rp30.000",
                agakLaenSchedule,
                "2D",
                R.drawable.poster1
        ));

        // Film 2: AVATAR
        List<String> avatarSchedule = new ArrayList<>();
        avatarSchedule.add("12:15");
        avatarSchedule.add("15:55");
        avatarSchedule.add("19:05");
        avatarSchedule.add("19:35");

        filmList.add(new FilmScheduleItem(
                "AVATAR: FIRE AND ASH",
                "Sci-fi, Adventure, Fantasy",
                "3j 17m",
                "James Cameron",
                "R 13+",
                "Rp30.000",
                avatarSchedule,
                "2D",
                R.drawable.poster2
        ));

        // Film 3: TIMUR
        List<String> timurSchedule = new ArrayList<>();
        timurSchedule.add("11:00");
        timurSchedule.add("13:20");
        timurSchedule.add("15:40");
        timurSchedule.add("18:00");

        filmList.add(new FilmScheduleItem(
                "TIMUR",
                "Action",
                "1j 41m",
                "Iko Uwais",
                "D 17+",
                "Rp30.000",
                timurSchedule,
                "2D",
                R.drawable.poster3
        ));

        // Film 4: RIBA
        List<String> ribaSchedule = new ArrayList<>();
        ribaSchedule.add("12:30");
        ribaSchedule.add("14:30");
        ribaSchedule.add("16:30");
        ribaSchedule.add("18:30");
        ribaSchedule.add("20:30");

        filmList.add(new FilmScheduleItem(
                "RIBA",
                "Horror",
                "1j 35m",
                "Adhe Dharmastriya",
                "D 17+",
                "Rp30.000",
                ribaSchedule,
                "2D",
                R.drawable.poster4
        ));

        // Film 5: QORIN 2
        List<String> qorinSchedule = new ArrayList<>();
        qorinSchedule.add("12:55");
        qorinSchedule.add("14:45");
        qorinSchedule.add("16:55");

        filmList.add(new FilmScheduleItem(
                "QORIN 2",
                "Horror",
                "1j 50m",
                "Ginanti Rona",
                "-",
                "Rp30.000",
                qorinSchedule,
                "2D",
                R.drawable.poster5
        ));
    }
}