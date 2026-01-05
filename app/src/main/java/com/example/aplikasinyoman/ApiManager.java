package com.example.aplikasinyoman;

import android.content.Context;
import android.util.Log;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;

public class ApiManager {
    private static final String TAG = "ApiManager";
    private static final String BASE_URL = "https://medicably-embolismic-teresita.ngrok-free.dev/aplikasinyoman/";

    private ApiService apiService;
    private Context context;

    // API Interface
    public interface ApiService {

        @FormUrlEncoded
        @POST("register_nyoman.php")
        Call<ApiResponse> register(
                @Field("phone_number") String phoneNumber,
                @Field("password") String password,
                @Field("name") String name
        );

        @FormUrlEncoded
        @POST("login_nyoman.php")
        Call<ApiResponse> login(
                @Field("phone_number") String phoneNumber,
                @Field("password") String password
        );
    }

    // Response Model
    public static class ApiResponse {
        private boolean success;
        private String message;
        private UserData data;

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public UserData getData() { return data; }
    }

    // UserData Model - UPDATE dengan field tambahan
    public static class UserData {
        private String id;
        private String phone_number;
        private String name;
        private String email;
        private String username;
        private String address;
        private String birth_date;
        private String gender;

        // Getters
        public String getId() { return id != null ? id : ""; }
        public String getPhoneNumber() { return phone_number != null ? phone_number : ""; }
        public String getName() { return name != null ? name : "User"; }
        public String getEmail() { return email != null ? email : ""; }
        public String getUsername() { return username != null ? username : ""; }
        public String getAddress() { return address != null ? address : ""; }
        public String getBirthDate() { return birth_date != null ? birth_date : ""; }
        public String getGender() { return gender != null ? gender : ""; }
    }

    // Callback Interface
    public interface ApiCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    public ApiManager(Context context) {
        this.context = context;

        // Logging interceptor untuk debugging
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        // OkHttp Client
        OkHttpClient client = new OkHttpClient.Builder()
                .addInterceptor(loggingInterceptor)
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();

        // Gson
        Gson gson = new GsonBuilder()
                .setLenient()
                .create();

        // Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();

        apiService = retrofit.create(ApiService.class);

        Log.d(TAG, "ApiManager initialized with BASE_URL: " + BASE_URL);
    }

    // REGISTER
    public void register(String phoneNumber, String password, String name, ApiCallback callback) {
        Log.d(TAG, "Register request - Phone: " + phoneNumber + ", Name: " + name);

        apiService.register(phoneNumber, password, name)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            ApiResponse apiResponse = response.body();
                            Log.d(TAG, "Register success: " + apiResponse.getMessage());

                            String jsonResponse = new Gson().toJson(apiResponse);
                            callback.onSuccess(jsonResponse);
                        } else {
                            String errorMsg = "Registrasi gagal";
                            try {
                                if (response.errorBody() != null) {
                                    String errorBody = response.errorBody().string();
                                    Log.e(TAG, "Error body: " + errorBody);
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing error response: " + e.getMessage());
                            }

                            if (response.code() == 404) {
                                errorMsg = "Endpoint tidak ditemukan. Periksa URL API Anda: " + BASE_URL;
                            } else if (response.code() == 500) {
                                errorMsg = "Server error. Periksa backend API Anda.";
                            }

                            callback.onError(errorMsg);
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Log.e(TAG, "Network error: " + t.getMessage());
                        String errorMsg = "Gagal terhubung ke server";

                        if (t.getMessage() != null) {
                            if (t.getMessage().contains("Unable to resolve host")) {
                                errorMsg = "Server tidak ditemukan. Periksa URL: " + BASE_URL;
                            } else if (t.getMessage().contains("timeout")) {
                                errorMsg = "Koneksi timeout. Periksa koneksi internet Anda.";
                            } else if (t.getMessage().contains("Failed to connect")) {
                                errorMsg = "Tidak dapat terhubung ke server. Pastikan server berjalan.";
                            }
                        }

                        callback.onError(errorMsg);
                    }
                });
    }

    // LOGIN
    public void login(String phoneNumber, String password, ApiCallback callback) {
        Log.d(TAG, "Login request - Phone: " + phoneNumber);

        apiService.login(phoneNumber, password)
                .enqueue(new Callback<ApiResponse>() {
                    @Override
                    public void onResponse(Call<ApiResponse> call, Response<ApiResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            ApiResponse apiResponse = response.body();
                            Log.d(TAG, "Login response: " + new Gson().toJson(apiResponse));

                            // Cek apakah login berhasil
                            if (apiResponse.isSuccess()) {
                                String jsonResponse = new Gson().toJson(apiResponse);
                                callback.onSuccess(jsonResponse);
                            } else {
                                // Login gagal, kirim pesan error dari server
                                callback.onError(apiResponse.getMessage());
                            }
                        } else {
                            String errorMsg = "Login gagal";
                            try {
                                if (response.errorBody() != null) {
                                    String errorBody = response.errorBody().string();
                                    Log.e(TAG, "Error body: " + errorBody);
                                    errorMsg = "Login gagal: " + errorBody;
                                }
                            } catch (Exception e) {
                                Log.e(TAG, "Error parsing error response: " + e.getMessage());
                            }
                            callback.onError(errorMsg);
                        }
                    }

                    @Override
                    public void onFailure(Call<ApiResponse> call, Throwable t) {
                        Log.e(TAG, "Network error: " + t.getMessage());
                        String errorMsg = "Gagal terhubung ke server";

                        if (t.getMessage() != null) {
                            if (t.getMessage().contains("Unable to resolve host")) {
                                errorMsg = "Server tidak ditemukan. Periksa URL: " + BASE_URL;
                            } else if (t.getMessage().contains("timeout")) {
                                errorMsg = "Koneksi timeout. Periksa koneksi internet Anda.";
                            } else if (t.getMessage().contains("Failed to connect")) {
                                errorMsg = "Tidak dapat terhubung ke server. Pastikan server berjalan.";
                            }
                        }

                        callback.onError(errorMsg);
                    }
                });
    }

    public void shutdown() {
        Log.d(TAG, "ApiManager shutdown");
    }
}