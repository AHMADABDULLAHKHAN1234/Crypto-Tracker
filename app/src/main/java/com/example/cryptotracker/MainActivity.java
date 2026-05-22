package com.example.cryptotracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private RecyclerView rvCrypto;
    private CryptoAdapter adapter;
    private SwipeRefreshLayout swipeRefreshLayout;
    private ProgressBar progressBar;
    private CoinGeckoApi api;
    private SharedPreferences sharedPreferences;
    private static final String PREFS_NAME = "CryptoPrefs";
    private static final String FAVORITES_KEY = "favorites";
    
    private final Handler refreshHandler = new Handler(Looper.getMainLooper());
    private static final long REFRESH_INTERVAL = 60 * 1000; // 1 minute

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        rvCrypto = findViewById(R.id.rvCrypto);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        progressBar = findViewById(R.id.progressBar);

        sharedPreferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        rvCrypto.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CryptoAdapter(this::toggleFavorite);
        rvCrypto.setAdapter(adapter);

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("https://api.coingecko.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        api = retrofit.create(CoinGeckoApi.class);

        swipeRefreshLayout.setOnRefreshListener(this::fetchCryptoData);

        fetchCryptoData();
        startAutoRefresh();
    }

    private void fetchCryptoData() {
        if (!swipeRefreshLayout.isRefreshing()) {
            progressBar.setVisibility(View.VISIBLE);
        }

        api.getMarkets("usd", "market_cap_desc", 50, 1, false)
                .enqueue(new Callback<List<CryptoCurrency>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<CryptoCurrency>> call, @NonNull Response<List<CryptoCurrency>> response) {
                        progressBar.setVisibility(View.GONE);
                        swipeRefreshLayout.setRefreshing(false);
                        
                        if (response.isSuccessful() && response.body() != null) {
                            List<CryptoCurrency> list = response.body();
                            updateFavoritesStatus(list);
                            adapter.setCryptoList(list);
                        } else {
                            Toast.makeText(MainActivity.this, "Failed to fetch data", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<List<CryptoCurrency>> call, @NonNull Throwable t) {
                        progressBar.setVisibility(View.GONE);
                        swipeRefreshLayout.setRefreshing(false);
                        Toast.makeText(MainActivity.this, "Network Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateFavoritesStatus(List<CryptoCurrency> list) {
        Set<String> favorites = sharedPreferences.getStringSet(FAVORITES_KEY, new HashSet<>());
        if (favorites != null) {
            for (CryptoCurrency crypto : list) {
                crypto.setFavorite(favorites.contains(crypto.getId()));
            }
        }
    }

    private void toggleFavorite(CryptoCurrency crypto) {
        Set<String> currentFavorites = sharedPreferences.getStringSet(FAVORITES_KEY, new HashSet<>());
        Set<String> favorites = new HashSet<>(currentFavorites != null ? currentFavorites : new HashSet<>());
        if (crypto.isFavorite()) {
            favorites.add(crypto.getId());
        } else {
            favorites.remove(crypto.getId());
        }
        sharedPreferences.edit().putStringSet(FAVORITES_KEY, favorites).apply();
    }

    private void startAutoRefresh() {
        refreshHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                fetchCryptoData();
                refreshHandler.postDelayed(this, REFRESH_INTERVAL);
            }
        }, REFRESH_INTERVAL);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        refreshHandler.removeCallbacksAndMessages(null);
    }
}
