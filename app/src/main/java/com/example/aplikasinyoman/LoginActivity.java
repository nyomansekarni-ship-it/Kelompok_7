package com.example.aplikasinyoman;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private TextView btnBack, btnTogglePassword, btnMasuk, btnDaftar;
    private TextView btnResetPassword, btnLayananPelanggan;
    private EditText etPhoneNumber, etPassword;
    private boolean isPasswordVisible = false;
    private ApiManager apiManager;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        apiManager = new ApiManager(this);
        sharedPreferences = getSharedPreferences("TixIdPrefs", MODE_PRIVATE);

        // Cek apakah user sudah login
        if (sharedPreferences.getBoolean("is_logged_in", false)) {
            navigateToHome();
            return;
        }

        initViews();
        setupButtonStyles();
        setupListeners();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etPassword = findViewById(R.id.etPassword);
        btnMasuk = findViewById(R.id.btnMasuk);
        btnDaftar = findViewById(R.id.btnDaftar);
        btnResetPassword = findViewById(R.id.btnResetPassword);
        btnLayananPelanggan = findViewById(R.id.btnLayananPelanggan);
    }

    private void setupButtonStyles() {
        setRoundedBackground(btnMasuk, "#E8E8E8", 8);
        setRoundedBackgroundWithBorder(btnDaftar, "#FFFFFF", "#000000", 8, 2);
    }

    private void setRoundedBackground(TextView view, String color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(Color.parseColor(color));
        drawable.setCornerRadius(radius * getResources().getDisplayMetrics().density);
        view.setBackground(drawable);
    }

    private void setRoundedBackgroundWithBorder(TextView view, String bgColor, String borderColor, int radius, int strokeWidth) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(Color.parseColor(bgColor));
        drawable.setCornerRadius(radius * getResources().getDisplayMetrics().density);
        drawable.setStroke((int)(strokeWidth * getResources().getDisplayMetrics().density), Color.parseColor(borderColor));
        view.setBackground(drawable);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnTogglePassword.setOnClickListener(v -> togglePasswordVisibility());

        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                validateInputs();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        etPhoneNumber.addTextChangedListener(textWatcher);
        etPassword.addTextChangedListener(textWatcher);

        btnMasuk.setOnClickListener(v -> handleLogin());

        btnResetPassword.setOnClickListener(v -> {
            Toast.makeText(this, "Reset Password diklik", Toast.LENGTH_SHORT).show();
        });

        btnDaftar.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });

        btnLayananPelanggan.setOnClickListener(v -> {
            Toast.makeText(this, "Layanan Pelanggan diklik", Toast.LENGTH_SHORT).show();
        });
    }

    private void togglePasswordVisibility() {
        if (isPasswordVisible) {
            etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
            btnTogglePassword.setText("👁");
            isPasswordVisible = false;
        } else {
            etPassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            btnTogglePassword.setText("👁‍🗨");
            isPasswordVisible = true;
        }
        etPassword.setSelection(etPassword.getText().length());
    }

    private void validateInputs() {
        String phone = etPhoneNumber.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        boolean isValid = !phone.isEmpty() && phone.length() >= 8 && !password.isEmpty();

        if (isValid) {
            btnMasuk.setClickable(true);
            btnMasuk.setEnabled(true);
            btnMasuk.setFocusable(true);
            setRoundedBackground(btnMasuk, "#1E90FF", 8);
            btnMasuk.setTextColor(Color.WHITE);
        } else {
            btnMasuk.setClickable(false);
            btnMasuk.setEnabled(false);
            btnMasuk.setFocusable(false);
            setRoundedBackground(btnMasuk, "#E8E8E8", 8);
            btnMasuk.setTextColor(Color.parseColor("#CCCCCC"));
        }
    }

    private void handleLogin() {
        String phone = etPhoneNumber.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (phone.length() < 8) {
            Toast.makeText(this, "Nomor handphone tidak valid", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password minimal 6 karakter", Toast.LENGTH_SHORT).show();
            return;
        }

        String fullPhone = phone.startsWith("+62") ? phone : "+62" + phone;

        btnMasuk.setEnabled(false);
        String originalText = btnMasuk.getText().toString();
        btnMasuk.setText("Memproses...");

        apiManager.login(fullPhone, password, new ApiManager.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                runOnUiThread(() -> {
                    try {
                        Log.d(TAG, "Login response: " + response);
                        JSONObject json = new JSONObject(response);
                        boolean success = json.optBoolean("success", false);
                        String message = json.optString("message", "Tidak ada pesan");

                        if (success) {
                            // Simpan SEMUA data user untuk Profile
                            if (json.has("data")) {
                                JSONObject data = json.getJSONObject("data");

                                SharedPreferences.Editor editor = sharedPreferences.edit();

                                // Ambil data
                                String name = data.optString("name", "User");
                                String username = data.optString("username", "");

                                // Simpan data
                                editor.putString("user_id", data.optString("id", ""));
                                editor.putString("user_name", name);
                                editor.putString("user_phone", data.optString("phone_number", fullPhone));
                                editor.putString("user_email", data.optString("email", ""));

                                // USERNAME: Kalau kosong pakai nama (bukan phone)
                                editor.putString("user_username", username.isEmpty() ? name : username);

                                editor.putString("user_address", data.optString("address", ""));
                                editor.putString("user_birth_date", data.optString("birth_date", ""));
                                editor.putString("user_gender", data.optString("gender", ""));

                                // Status login
                                editor.putBoolean("is_logged_in", true);

                                editor.apply();

                                Log.d(TAG, "User data saved to SharedPreferences");
                            }

                            Toast.makeText(LoginActivity.this, "Login berhasil!", Toast.LENGTH_SHORT).show();
                            navigateToHome();

                        } else {
                            Toast.makeText(LoginActivity.this, message, Toast.LENGTH_SHORT).show();
                            resetButton(originalText);
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Parsing error: " + e.getMessage());
                        e.printStackTrace();
                        Toast.makeText(LoginActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        resetButton(originalText);
                    }
                });
            }

            @Override
            public void onError(String error) {
                runOnUiThread(() -> {
                    Log.e(TAG, "Login error: " + error);
                    Toast.makeText(LoginActivity.this, "Login gagal: " + error, Toast.LENGTH_SHORT).show();
                    resetButton(originalText);
                });
            }
        });
    }

    private void navigateToHome() {
        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void resetButton(String originalText) {
        btnMasuk.setEnabled(true);
        btnMasuk.setText(originalText);
        validateInputs();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (apiManager != null) apiManager.shutdown();
    }
}