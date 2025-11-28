package com.example.movie;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.widget.ImageView;
import android.widget.SearchView;
import android.widget.TextView;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchActivity extends AppCompatActivity {

    private RecyclerView recyclerViewMovies;
    private RecyclerView recyclerViewShows;
    private TmdbApi apiService;
    private TextView noMoviesTextView;
    private TextView noShowsTextView;
    private SearchView searchView;
    private Handler handler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        recyclerViewMovies = findViewById(R.id.movies_recycler_view);
        recyclerViewShows = findViewById(R.id.shows_recycler_view);
        noMoviesTextView = findViewById(R.id.no_movies_textview);
        noShowsTextView = findViewById(R.id.no_shows_textview);
        ImageView backArrow = findViewById(R.id.back_arrow);
        searchView = findViewById(R.id.search_view_activity);

        recyclerViewMovies.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerViewShows.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        apiService = RetrofitClient.getClient().create(TmdbApi.class);

        backArrow.setOnClickListener(v -> finish());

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
                    searchMovies(newText);
                    searchShows(newText);
                };
                handler.postDelayed(searchRunnable, 300); // 300ms delay
                return true;
            }
        });
    }

    private void searchMovies(String query) {
        apiService.searchMovies(Constants.TMDB_API_KEY, query)
                .enqueue(new Callback<MovieResponse>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().results != null && !response.body().results.isEmpty()) {
                            List<Movie> movies = response.body().results;
                            recyclerViewMovies.setAdapter(new MovieAdapter(SearchActivity.this, movies));
                            noMoviesTextView.setVisibility(View.GONE);
                        } else {
                            recyclerViewMovies.setAdapter(null);
                            noMoviesTextView.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onFailure(Call<MovieResponse> call, Throwable t) {
                        recyclerViewMovies.setAdapter(null);
                        noMoviesTextView.setVisibility(View.VISIBLE);
                    }
                });
    }

    private void searchShows(String query) {
        apiService.searchShows(Constants.TMDB_API_KEY, query)
                .enqueue(new Callback<MovieResponse>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().results != null && !response.body().results.isEmpty()) {
                            List<Movie> shows = response.body().results;
                            recyclerViewShows.setAdapter(new MovieAdapter(SearchActivity.this, shows));
                            noShowsTextView.setVisibility(View.GONE);
                        } else {
                            recyclerViewShows.setAdapter(null);
                            noShowsTextView.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onFailure(Call<MovieResponse> call, Throwable t) {
                        recyclerViewShows.setAdapter(null);
                        noShowsTextView.setVisibility(View.VISIBLE);
                    }
                });
    }
}
