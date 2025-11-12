package com.example.movie;

import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class HomeFragment extends Fragment {

    private ViewPager2 viewPagerUpcoming;
    private RecyclerView recyclerTrendingMovies, recyclerTrendingShows;
    private MovieAdapter trendingMoviesAdapter, trendingShowsAdapter;
    private UpcomingAdapter upcomingAdapter;
    private static final String API_KEY = "35befdce94ee3c9701aa0549fbfa5e83";
    private Handler sliderHandler = new Handler();
    private int currentPage = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        viewPagerUpcoming = view.findViewById(R.id.viewpager_upcoming);
        recyclerTrendingMovies = view.findViewById(R.id.recycler_trending_movies);
        recyclerTrendingShows = view.findViewById(R.id.recycler_trending_shows);

        recyclerTrendingMovies.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        recyclerTrendingShows.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );

        fetchUpcomingMovies();
        fetchTrendingMovies();
        fetchTrendingShows();

        return view;
    }

    // --- Fetch Upcoming Movies ---
    private void fetchUpcomingMovies() {
        TmdbApi api = TmdbClient.getInstance().getApi();

        api.getTrendingMovies(API_KEY).enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Movie> upcoming = response.body().getResults();
                    upcomingAdapter = new UpcomingAdapter(getContext(), upcoming);
                    viewPagerUpcoming.setAdapter(upcomingAdapter);

                    // Auto-slide logic
                    sliderHandler.postDelayed(sliderRunnable, 4000);
                } else {
                    Toast.makeText(getContext(), "Failed to load upcoming movies", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MovieResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- Fetch Trending Movies ---
    private void fetchTrendingMovies() {
        TmdbApi api = TmdbClient.getInstance().getApi();

        api.getTrendingMovies(API_KEY).enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Movie> movies = response.body().getResults();
                    trendingMoviesAdapter = new MovieAdapter(getContext(), movies);
                    recyclerTrendingMovies.setAdapter(trendingMoviesAdapter);
                } else {
                    Toast.makeText(getContext(), "Failed to load trending movies", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MovieResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // --- Fetch Trending Shows ---
    private void fetchTrendingShows() {
        TmdbApi api = TmdbClient.getInstance().getApi();

        api.getTrendingShows(API_KEY).enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Movie> shows = response.body().getResults();
                    trendingShowsAdapter = new MovieAdapter(getContext(), shows);
                    recyclerTrendingShows.setAdapter(trendingShowsAdapter);
                } else {
                    Toast.makeText(getContext(), "Failed to load trending shows", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<MovieResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Auto-slide logic for ViewPager2
    private final Runnable sliderRunnable = new Runnable() {
        @Override
        public void run() {
            if (upcomingAdapter != null && upcomingAdapter.getItemCount() > 0) {
                currentPage = (currentPage + 1) % upcomingAdapter.getItemCount();
                viewPagerUpcoming.setCurrentItem(currentPage, true);
                sliderHandler.postDelayed(this, 4000);
            }
        }
    };

    @Override
    public void onPause() {
        super.onPause();
        sliderHandler.removeCallbacks(sliderRunnable);
    }

    @Override
    public void onResume() {
        super.onResume();
        sliderHandler.postDelayed(sliderRunnable, 4000);
    }
}
