package com.example.movie;

import android.content.Intent;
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

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private ViewPager2 viewPagerUpcoming;
    private RecyclerView recyclerTrendingMovies, recyclerTrendingShows;
    private MovieAdapter trendingMoviesAdapter, trendingShowsAdapter;
    private UpcomingAdapter upcomingAdapter;
    private static final String API_KEY = "35befdce94ee3c9701aa0549fbfa5e83"; // keep your key
    private Handler sliderHandler = new Handler();
    private int currentPage = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_home, container, false);

        // Make sure fragment_home.xml contains ViewPager2 with id viewpager_upcoming (see XML below)
        viewPagerUpcoming = root.findViewById(R.id.viewpager_upcoming);
        recyclerTrendingMovies = root.findViewById(R.id.recycler_trending_movies);
        recyclerTrendingShows = root.findViewById(R.id.recycler_trending_shows);

        recyclerTrendingMovies.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );
        recyclerTrendingShows.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );

        // initialize adapters with empty lists to avoid nulls
        upcomingAdapter = new UpcomingAdapter(getContext(), new ArrayList<>());
        viewPagerUpcoming.setAdapter(upcomingAdapter);

        trendingMoviesAdapter = new MovieAdapter(getContext(), new ArrayList<>());
        recyclerTrendingMovies.setAdapter(trendingMoviesAdapter);

        trendingShowsAdapter = new MovieAdapter(getContext(), new ArrayList<>());
        recyclerTrendingShows.setAdapter(trendingShowsAdapter);

        fetchUpcomingMoviesAndShows();
        fetchTrendingMovies();
        fetchTrendingShows();

        // page change listener to update currentPage index correctly
        viewPagerUpcoming.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                currentPage = position;
            }
        });

        return root;
    }

    // --- Fetch upcoming movies AND upcoming tv shows (merge into upcoming carousel) ---
    private void fetchUpcomingMoviesAndShows() {
        TmdbApi api = TmdbClient.getInstance().getApi();

        // First fetch upcoming movies
        api.getUpcomingMovies(API_KEY).enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                List<Movie> combined = new ArrayList<>();
                if (response.isSuccessful() && response.body() != null) {
                    combined.addAll(response.body().getResults());
                }

                // now fetch on_the_air TV and append to the combined list
                api.getOnTheAirShows(API_KEY).enqueue(new Callback<MovieResponse>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call2, Response<MovieResponse> response2) {
                        if (response2.isSuccessful() && response2.body() != null) {
                            combined.addAll(response2.body().getResults());
                        }

                        // update adapter & start auto-slide if there are items
                        upcomingAdapter.updateList(combined);
                        if (combined.size() > 0) {
                            sliderHandler.removeCallbacks(sliderRunnable);
                            sliderHandler.postDelayed(sliderRunnable, 4000);
                        }
                    }

                    @Override
                    public void onFailure(Call<MovieResponse> call2, Throwable t) {
                        // still update with movies if any
                        upcomingAdapter.updateList(combined);
                    }
                });
            }

            @Override
            public void onFailure(Call<MovieResponse> call, Throwable t) {
                Toast.makeText(getContext(), "Failed to load upcoming items", Toast.LENGTH_SHORT).show();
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
            if (upcomingAdapter != null && upcomingAdapter.getItemCount() > 0 && viewPagerUpcoming != null) {
                int next = (currentPage + 1) % upcomingAdapter.getItemCount();
                viewPagerUpcoming.setCurrentItem(next, true);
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
