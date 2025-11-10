package com.example.movie;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchActivity extends AppCompatActivity {

    private RecyclerView recyclerViewMovies;
    private RecyclerView recyclerViewShows;
    private TmdbApi apiService;
    private String query;
    private TextView noMoviesTextView;
    private TextView noShowsTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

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

        searchMovies();
        searchShows();

        backArrow.setOnClickListener(v -> finish());
    }

    private void searchMovies() {
        apiService.searchMovies(Constants.TMDB_API_KEY, query)
                .enqueue(new Callback<MovieResponse>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().results != null && !response.body().results.isEmpty()) {
                            List<Movie> movies = response.body().results;
                            recyclerViewMovies.setAdapter(new MovieAdapter(SearchActivity.this, movies));
                            noMoviesTextView.setVisibility(View.GONE);
                        } else {
                            recyclerViewMovies.setVisibility(View.GONE);
                            noMoviesTextView.setVisibility(View.VISIBLE);
                            loadTrendingMovies();
                        }
                    }

                    @Override
                    public void onFailure(Call<MovieResponse> call, Throwable t) {
                        recyclerViewMovies.setVisibility(View.GONE);
                        noMoviesTextView.setVisibility(View.VISIBLE);
                        loadTrendingMovies();
                    }
                });
    }

    private void searchShows() {
        apiService.searchShows(Constants.TMDB_API_KEY, query)
                .enqueue(new Callback<MovieResponse>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                        if (response.isSuccessful() && response.body() != null && response.body().results != null && !response.body().results.isEmpty()) {
                            List<Movie> shows = response.body().results;
                            recyclerViewShows.setAdapter(new MovieAdapter(SearchActivity.this, shows));
                            noShowsTextView.setVisibility(View.GONE);
                        } else {
                            recyclerViewShows.setVisibility(View.GONE);
                            noShowsTextView.setVisibility(View.VISIBLE);
                            loadTrendingShows();
                        }
                    }

                    @Override
                    public void onFailure(Call<MovieResponse> call, Throwable t) {
                        recyclerViewShows.setVisibility(View.GONE);
                        noShowsTextView.setVisibility(View.VISIBLE);
                        loadTrendingShows();
                    }
                });
    }

    private void loadTrendingMovies() {
        apiService.getTrendingMovies(Constants.TMDB_API_KEY)
                .enqueue(new Callback<MovieResponse>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                        if (response.isSuccessful()) {
                            List<Movie> movies = response.body().results;
                            recyclerViewMovies.setAdapter(new MovieAdapter(SearchActivity.this, movies));
                            recyclerViewMovies.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onFailure(Call<MovieResponse> call, Throwable t) { }
                });
    }

    private void loadTrendingShows() {
        apiService.getTrendingShows(Constants.TMDB_API_KEY)
                .enqueue(new Callback<MovieResponse>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                        if (response.isSuccessful()) {
                            List<Movie> shows = response.body().results;
                            recyclerViewShows.setAdapter(new MovieAdapter(SearchActivity.this, shows));
                            recyclerViewShows.setVisibility(View.VISIBLE);
                        }
                    }

                    @Override
                    public void onFailure(Call<MovieResponse> call, Throwable t) { }
                });
    }
}
