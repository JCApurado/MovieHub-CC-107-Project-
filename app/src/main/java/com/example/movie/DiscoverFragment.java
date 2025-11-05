package com.example.movie;

import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DiscoverFragment extends Fragment {

    RecyclerView recyclerTrendingMovies, recyclerTrendingShows;
    TmdbApi apiService;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_discover, container, false);

        recyclerTrendingMovies = view.findViewById(R.id.trending_movie);
        recyclerTrendingShows = view.findViewById(R.id.trending_shows);

        setupRecycler(recyclerTrendingMovies);
        setupRecycler(recyclerTrendingShows);

        apiService = RetrofitClient.getClient().create(TmdbApi.class);

        loadTrendingMovies();
        loadTrendingShows();

        return view;
    }

    private void setupRecycler(RecyclerView recyclerView) {
        recyclerView.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );
    }

    private void loadTrendingMovies() {
        apiService.getTrendingMovies(Constants.TMDB_API_KEY)
                .enqueue(new Callback<Movie>() {
                    @Override
                    public void onResponse(Call<Movie> call, Response<Movie> response) {
                        if (response.isSuccessful()) {
                            List<Movie> movies = response.body().results;
                            recyclerTrendingMovies.setAdapter(new MovieAdapter(getContext(), movies));
                        }
                    }

                    @Override
                    public void onFailure(Call<Movie> call, Throwable t) { }
                });
    }

    private void loadTrendingShows() {
        apiService.getTrendingShows(Constants.TMDB_API_KEY)
                .enqueue(new Callback<Movie>() {
                    @Override
                    public void onResponse(Call<Movie> call, Response<Movie> response) {
                        if (response.isSuccessful()) {
                            List<Movie> shows = response.body().results;
                            recyclerTrendingShows.setAdapter(new MovieAdapter(getContext(), shows));
                        }
                    }

                    @Override
                    public void onFailure(Call<Movie> call, Throwable t) { }
                });
    }
}
