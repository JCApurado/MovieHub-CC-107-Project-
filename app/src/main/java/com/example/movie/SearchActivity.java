package com.example.movie;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.SearchView;
import android.widget.TextView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchActivity extends AppCompatActivity {

    private static final String TAG = "SearchActivity";

    private RecyclerView recyclerViewMovies;
    private RecyclerView recyclerViewShows;
    private TmdbApi apiService;

    private boolean includeAdult = false;

    private TextView noMoviesTextView;
    private TextView noShowsTextView;

    private DatabaseHelper myDb;
    private String username;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    private ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search);


        recyclerViewMovies = findViewById(R.id.movies_recycler_view);
        recyclerViewShows = findViewById(R.id.shows_recycler_view);
        noMoviesTextView = findViewById(R.id.no_movies_textview);
        noShowsTextView = findViewById(R.id.no_shows_textview);
        ImageView backArrow = findViewById(R.id.back_arrow);
        SearchView searchView = findViewById(R.id.search_view_activity);

        recyclerViewMovies.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerViewShows.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        apiService = RetrofitClient.getClient().create(TmdbApi.class);
        myDb = new DatabaseHelper(this);

        SharedPreferences sp = this.getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        username = sp.getString("username", null);

        loadAdultContentSetting();

        backArrow.setOnClickListener(v -> finish());

        String initialQuery = getIntent().getStringExtra("query");
        if (initialQuery != null && !initialQuery.isEmpty()) {
            searchView.setQuery(initialQuery, false); // Set text without submitting
            searchMovies(initialQuery);
            searchShows(initialQuery);
        }

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (searchRunnable != null) {
                    handler.removeCallbacks(searchRunnable);
                }
                searchRunnable = () -> {
                    if (newText.isEmpty()) {
                        recyclerViewMovies.setAdapter(null);
                        recyclerViewShows.setAdapter(null);
                        noMoviesTextView.setVisibility(View.GONE);
                        noShowsTextView.setVisibility(View.GONE);
                    } else {
                        searchMovies(newText);
                        searchShows(newText);
                    }
                };
                handler.postDelayed(searchRunnable, 300); // 300ms delay
                return true;
            }
        });
    }

    private void setupInstantInternetListener() {
        connectivityManager = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (connectivityManager == null) return;

        NetworkRequest networkRequest = new NetworkRequest.Builder().build();

        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onLost(@NonNull Network network) {
                runOnUiThread(() -> {
                    startActivity(new Intent(SearchActivity.this, NoInternetActivity.class));
                    finish();
                });
            }
        };

        connectivityManager.registerNetworkCallback(networkRequest, networkCallback);
    }

    private boolean isInternetAvailable() {
        if (connectivityManager == null) return false;

        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(connectivityManager.getActiveNetwork());
        return capabilities != null &&
                (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (connectivityManager != null && networkCallback != null) {
            connectivityManager.unregisterNetworkCallback(networkCallback);
        }
    }

    // ------------------ Original Methods Below ------------------

    private void loadAdultContentSetting() {
        if (username != null) {
            try (Cursor cursor = myDb.getUserData(username)) {
                if (cursor.moveToFirst()) {
                    int adultContentIndex = cursor.getColumnIndex(DatabaseHelper.COL_ADULT_CONTENT);
                    if (adultContentIndex != -1) {
                        includeAdult = cursor.getInt(adultContentIndex) == 1;
                        Log.d(TAG, "Adult content setting loaded: " + includeAdult);
                    }
                }
            }
        } else {
            includeAdult = false;
            Log.d(TAG, "Guest user, adult content disabled.");
        }
    }

    private void searchMovies(String query) {
        Map<String, String> options = new HashMap<>();
        options.put("api_key", Constants.TMDB_API_KEY);
        options.put("include_adult", String.valueOf(includeAdult));

        apiService.searchMovies(options, query)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<Movie> call, @NonNull Response<Movie> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().results != null && !response.body().results.isEmpty()) {
                            List<Movie> movies = response.body().results;
                            recyclerViewMovies.setAdapter(
                                    new MovieAdapter(SearchActivity.this, movies, movie -> saveToRecentlyViewed(
                                            String.valueOf(movie.id),
                                            movie.title,
                                            movie.poster_path, "movie",
                                            movie.isAdult()
                                    ))
                            );
                            noMoviesTextView.setVisibility(View.GONE);
                            recyclerViewMovies.setVisibility(View.VISIBLE);
                        } else {
                            recyclerViewMovies.setAdapter(null);
                            noMoviesTextView.setVisibility(View.VISIBLE);
                            recyclerViewMovies.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Movie> call, @NonNull Throwable t) {
                        recyclerViewMovies.setAdapter(null);
                        noMoviesTextView.setVisibility(View.VISIBLE);
                        recyclerViewMovies.setVisibility(View.GONE);
                    }
                });
    }

    private void searchShows(String query) {
        Map<String, String> options = new HashMap<>();
        options.put("api_key", Constants.TMDB_API_KEY);
        options.put("include_adult", String.valueOf(includeAdult));

        apiService.searchShows(options, query)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<TvShow> call, @NonNull Response<TvShow> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().results != null && !response.body().results.isEmpty()) {
                            List<TvShow> shows = response.body().results;
                            recyclerViewShows.setAdapter(
                                    new TvShowAdapter(SearchActivity.this, shows, show -> saveToRecentlyViewed(
                                            String.valueOf(show.id),
                                            show.name,
                                            show.poster_path,
                                            "tv",
                                            show.isAdult()
                                    ))
                            );
                            noShowsTextView.setVisibility(View.GONE);
                            recyclerViewShows.setVisibility(View.VISIBLE);
                        } else {
                            recyclerViewShows.setAdapter(null);
                            noShowsTextView.setVisibility(View.VISIBLE);
                            recyclerViewShows.setVisibility(View.GONE);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<TvShow> call, @NonNull Throwable t) {
                        recyclerViewShows.setAdapter(null);
                        noShowsTextView.setVisibility(View.VISIBLE);
                        recyclerViewShows.setVisibility(View.GONE);
                    }
                });
    }

    private void saveToRecentlyViewed(String id, String title, String poster, String type, boolean isAdult) {
        SharedPreferences prefs = getSharedPreferences(getRecentPrefsName(), Context.MODE_PRIVATE);
        long timestamp = System.currentTimeMillis();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(id, title + "|" + poster + "|" + timestamp + "|" + type + "|" + isAdult);
        editor.apply();
    }

    private String getRecentPrefsName() {
        if (username != null && !username.isEmpty()) {
            return "recent_views_" + username;  // ✅ per-account
        } else {
            return "recent_views_guest";        // ✅ guest history
        }
    }
}
