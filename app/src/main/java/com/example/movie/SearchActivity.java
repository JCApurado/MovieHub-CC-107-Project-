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
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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
    private String query;

    private boolean includeAdult = false;

    private TextView noMoviesTextView;
    private TextView noShowsTextView;

    private DatabaseHelper myDb;
    private String username;

    private ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        // Setup instant internet listener
        setupInstantInternetListener();

        recyclerViewMovies = findViewById(R.id.movies_recycler_view);
        recyclerViewShows = findViewById(R.id.shows_recycler_view);
        TextView queryTextView = findViewById(R.id.query_text_view);
        noMoviesTextView = findViewById(R.id.no_movies_textview);
        noShowsTextView = findViewById(R.id.no_shows_textview);
        ImageView backArrow = findViewById(R.id.back_arrow);

        recyclerViewMovies.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerViewShows.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        query = getIntent().getStringExtra("query");
        queryTextView.setText("Results for: " + query);

        apiService = RetrofitClient.getClient().create(TmdbApi.class);
        myDb = new DatabaseHelper(this);

        SharedPreferences sp = this.getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        username = sp.getString("username", null);

        loadAdultContentSetting();

        backArrow.setOnClickListener(v -> finish());
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!isInternetAvailable()) {
            startActivity(new Intent(SearchActivity.this, NoInternetActivity.class));
            finish();
            return;
        }
        searchMovies();
        searchShows();
    }

    private void setupInstantInternetListener() {
        connectivityManager = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (connectivityManager == null) return;

        NetworkRequest networkRequest = new NetworkRequest.Builder().build();

        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onLost(Network network) {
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

    private void searchMovies() {
        Map<String, String> options = new HashMap<>();
        options.put("api_key", Constants.TMDB_API_KEY);
        options.put("include_adult", String.valueOf(includeAdult));

        if (!includeAdult) {
            options.put("certification_country", "US");
            options.put("certification.lte", "PG-13");
        }

        apiService.searchMovies(options, query)
                .enqueue(new Callback<Movie>() {
                    @Override
                    public void onResponse(Call<Movie> call, Response<Movie> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().results != null && !response.body().results.isEmpty()) {
                            List<Movie> movies = response.body().results;
                            recyclerViewMovies.setAdapter(
                                    new MovieAdapter(SearchActivity.this, movies, movie -> saveToRecentlyViewed(String.valueOf(movie.id), movie.title, movie.poster_path, "movie"))
                            );
                            noMoviesTextView.setVisibility(View.GONE);
                        } else {
                            recyclerViewMovies.setVisibility(View.GONE);
                            noMoviesTextView.setVisibility(View.VISIBLE);
                            loadTrendingMovies();
                        }
                    }

                    @Override
                    public void onFailure(Call<Movie> call, Throwable t) {
                        recyclerViewMovies.setVisibility(View.GONE);
                        noMoviesTextView.setVisibility(View.VISIBLE);
                        loadTrendingMovies();
                    }
                });
    }

    private void searchShows() {
        Map<String, String> options = new HashMap<>();
        options.put("api_key", Constants.TMDB_API_KEY);
        options.put("include_adult", String.valueOf(includeAdult));

        if (!includeAdult) {
            options.put("certification_country", "US");
            options.put("certification.lte", "PG-13");
        }

        apiService.searchShows(options, query)
                .enqueue(new Callback<TvShow>() {
                    @Override
                    public void onResponse(Call<TvShow> call, Response<TvShow> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().results != null && !response.body().results.isEmpty()) {
                            List<TvShow> shows = response.body().results;
                            recyclerViewShows.setAdapter(
                                    new TvShowAdapter(SearchActivity.this, shows, show -> saveToRecentlyViewed(String.valueOf(show.id), show.name, show.poster_path, "tv"))
                            );
                            noShowsTextView.setVisibility(View.GONE);
                        } else {
                            recyclerViewShows.setVisibility(View.GONE);
                            noShowsTextView.setVisibility(View.VISIBLE);
                            loadTrendingShows();
                        }
                    }

                    @Override
                    public void onFailure(Call<TvShow> call, Throwable t) {
                        recyclerViewShows.setVisibility(View.GONE);
                        noShowsTextView.setVisibility(View.VISIBLE);
                        loadTrendingShows();
                    }
                });
    }

    private void loadTrendingMovies() {
        Map<String, String> options = new HashMap<>();
        options.put("api_key", Constants.TMDB_API_KEY);
        options.put("sort_by", "popularity.desc");
        options.put("include_adult", String.valueOf(includeAdult));

        if (!includeAdult) {
            options.put("certification_country", "US");
            options.put("certification.lte", "PG-13");
        }

        apiService.getTrendingMovies(options)
                .enqueue(new Callback<Movie>() {
                    @Override
                    public void onResponse(Call<Movie> call, Response<Movie> response) {
                        if (response.isSuccessful()) {
                            List<Movie> movies = response.body().results;
                            recyclerViewMovies.setAdapter(
                                    new MovieAdapter(SearchActivity.this, movies, movie -> saveToRecentlyViewed(String.valueOf(movie.id), movie.title, movie.poster_path, "movie"))
                            );
                            recyclerViewMovies.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onFailure(Call<Movie> call, Throwable t) { }
                });
    }

    private void loadTrendingShows() {
        Map<String, String> options = new HashMap<>();
        options.put("api_key", Constants.TMDB_API_KEY);
        options.put("sort_by", "popularity.desc");
        options.put("include_adult", String.valueOf(includeAdult));

        if (!includeAdult) {
            options.put("certification_country", "US");
            options.put("certification.lte", "PG-13");
        }

        apiService.getTrendingShows(options)
                .enqueue(new Callback<TvShow>() {
                    @Override
                    public void onResponse(Call<TvShow> call, Response<TvShow> response) {
                        if (response.isSuccessful()) {
                            List<TvShow> shows = response.body().results;
                            recyclerViewShows.setAdapter(
                                    new TvShowAdapter(SearchActivity.this, shows, show -> saveToRecentlyViewed(String.valueOf(show.id), show.name, show.poster_path, "tv"))
                            );
                            recyclerViewShows.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onFailure(Call<TvShow> call, Throwable t) { }
                });
    }

    private void saveToRecentlyViewed(String id, String title, String poster, String type) {
        SharedPreferences prefs = getSharedPreferences("recent_views", Context.MODE_PRIVATE);
        long timestamp = System.currentTimeMillis();
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(id, title + "|" + poster + "|" + timestamp + "|" + type);
        editor.apply();
    }
}
