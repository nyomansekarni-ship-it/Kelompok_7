package com.example.aplikasinyoman;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Log;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "RegisterActivity";

    private EditText etName, etPhoneNumber, etPassword, etConfirmPassword;
    private TextView btnBack, btnTogglePassword, btnToggleConfirmPassword, btnDaftar, btnMasuk;
    private boolean isPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;
    private ApiManager apiManager;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        apiManager = new ApiManager(this);
        sharedPreferences = getSharedPreferences("TixIdPrefs", MODE_PRIVATE);

        initViews();
        setupListeners();
        validateInputs();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        etName = findViewById(R.id.etName);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnTogglePassword = findViewById(R.id.btnTogglePassword);
        btnToggleConfirmPassword = findViewById(R.id.btnToggleConfirmPassword);
        btnDaftar = findViewById(R.id.btnDaftar);
        btnMasuk = findViewById(R.id.btnMasuk);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        btnTogglePassword.setOnClickListener(v -> togglePasswordVisibility(etPassword, true));
        btnToggleConfirmPassword.setOnClickListener(v -> togglePasswordVisibility(etConfirmPassword, false));

        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { validateInputs(); }
            @Override public void afterTextChanged(Editable s) {}
        };

        etName.addTextChangedListener(watcher);
        etPhoneNumber.addTextChangedListener(watcher);
        etPassword.addTextChangedListener(watcher);
        etConfirmPassword.addTextChangedListener(watcher);

        btnDaftar.setOnClickListener(v -> performRegister());
        btnMasuk.setOnClickListener(v -> finish());
    }

    private void togglePasswordVisibility(EditText editText, boolean isPassword) {
        if (isPassword) {
            if (isPasswordVisible) {
                editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                btnTogglePassword.setText("👁");
                isPasswordVisible = false;
            } else {
                editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                btnTogglePassword.setText("👁‍🗨");
                isPasswordVisible = true;
            }
        } else {
            if (isConfirmPasswordVisible) {
                editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                btnToggleConfirmPassword.setText("👁");
                isConfirmPasswordVisible = false;
            } else {
                editText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                btnToggleConfirmPassword.setText("👁‍🗨");
                isConfirmPasswordVisible = true;
            }
        }
        editText.setSelection(editText.getText().length());
    }

    private void validateInputs() {
        String name = etName.getText().toString().trim();
        String phone = etPhoneNumber.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm = etConfirmPassword.getText().toString().trim();

        boolean isValid = !name.isEmpty() && name.length() >= 3 &&
                !phone.isEmpty() && phone.length() >= 9 &&
                !password.isEmpty() && password.length() >= 6 &&
                password.equals(confirm);

        btnDaftar.setEnabled(isValid);
        btnDaftar.setClickable(isValid);
        btnDaftar.setFocusable(isValid);
        btnDaftar.setBackgroundColor(isValid ? Color.parseColor("#FF0000") : Color.parseColor("#E8E8E8"));
        btnDaftar.setTextColor(isValid ? Color.WHITE : Color.parseColor("#CCCCCC"));
    }

    private void performRegister() {
        String name = etName.getText().toString().trim();
        String phone = etPhoneNumber.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirm = etConfirmPassword.getText().toString().trim();

        if (!password.equals(confirm)) {
            Toast.makeText(this, "Password tidak cocok", Toast.LENGTH_SHORT).show();
            return;
        }
        if (name.length() < 3 || phone.length() < 9 || password.length() < 6) {
            Toast.makeText(this, "Periksa kembali input Anda", Toast.LENGTH_SHORT).show();
            return;
        }

        String fullPhone = phone.startsWith("+62") ? phone : "+62" + phone;

        btnDaftar.setEnabled(false);
        btnDaftar.setText("Memproses...");

        apiManager.register(fullPhone, password, name, new ApiManager.ApiCallback() {
            @Override
            public void onSuccess(String response) {
                try {
                    Log.d(TAG, "Raw response: " + response);
                    JSONObject json = new JSONObject(response);
                    boolean success = json.optBoolean("success", false);
                    String message = json.optString("message", "Tidak ada pesan");

                    if (success) {
                        Toast.makeText(RegisterActivity.this,
                                "Registrasi berhasil! Silakan login",
                                Toast.LENGTH_LONG).show();
                        navigateToLogin();
                    } else {
                        Toast.makeText(RegisterActivity.this,
                                "Registrasi gagal: " + message,
                                Toast.LENGTH_SHORT).show();
                        resetButton();
                    }
                } catch (Exception e) {
                    Log.e(TAG, "Parsing error: " + e.getMessage());
                    Toast.makeText(RegisterActivity.this,
                            "Error parsing response", Toast.LENGTH_SHORT).show();
                    resetButton();
                }
            }

            @Override
            public void onError(String error) {
                Toast.makeText(RegisterActivity.this,
                        "Gagal terhubung ke server: " + error,
                        Toast.LENGTH_SHORT).show();
                resetButton();
            }
        });
    }

    private void resetButton() {
        btnDaftar.setEnabled(true);
        btnDaftar.setText("Daftar");
        validateInputs();
    }

    private void navigateToLogin() {
        // Kembali ke LoginActivity setelah registrasi berhasil
        Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (apiManager != null) apiManager.shutdown();
    }
}