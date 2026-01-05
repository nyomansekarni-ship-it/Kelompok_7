package com.example.aplikasinyoman;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class SelectCityActivity extends AppCompatActivity {

    private TextView btnBack, btnUseLocation;
    private EditText searchCity;
    private RecyclerView rvCities;
    private CityAdapter cityAdapter;
    private List<String> cityList;
    private List<String> filteredList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_city);

        initViews();
        setupCityData();
        setupRecyclerView();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        btnUseLocation = findViewById(R.id.btnUseLocation);
        searchCity = findViewById(R.id.searchCity);
        rvCities = findViewById(R.id.rvCities);
    }

    private void setupCityData() {
        cityList = new ArrayList<>();
        cityList.add("AMBON");
        cityList.add("BALI");
        cityList.add("BALIKPAPAN");
        cityList.add("BANDUNG");
        cityList.add("BANJARBARU");
        cityList.add("BANJARMASIN");
        cityList.add("BATAM");
        cityList.add("BAUBAU");
        cityList.add("BEKASI");
        cityList.add("BENGKULU");
        cityList.add("BINJAI");
        cityList.add("BLITAR");
        cityList.add("PALEMBANG");

        filteredList = new ArrayList<>(cityList);
    }

    private void setupRecyclerView() {
        cityAdapter = new CityAdapter(filteredList, new CityAdapter.OnCityClickListener() {
            @Override
            public void onCityClick(String city) {
                // Kirim kota yang dipilih kembali ke BioskopActivity
                Intent resultIntent = new Intent();
                resultIntent.putExtra("selected_city", city);
                setResult(RESULT_OK, resultIntent);
                finish();
            }
        });

        rvCities.setLayoutManager(new LinearLayoutManager(this));
        rvCities.setAdapter(cityAdapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnUseLocation.setOnClickListener(v -> {
            Toast.makeText(this, "Menggunakan lokasi saat ini", Toast.LENGTH_SHORT).show();
            // TODO: Implement GPS location
        });

        searchCity.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterCities(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterCities(String query) {
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(cityList);
        } else {
            String lowerQuery = query.toLowerCase();
            for (String city : cityList) {
                if (city.toLowerCase().contains(lowerQuery)) {
                    filteredList.add(city);
                }
            }
        }
        cityAdapter.notifyDataSetChanged();
    }
}