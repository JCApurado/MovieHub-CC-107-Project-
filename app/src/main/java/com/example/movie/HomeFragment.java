package com.example.movie;

import android.content.Intent;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    RecyclerView recyclerRecent, recyclerTrendingMovies, recyclerTrendingShows;
    TmdbApi apiService;
    SearchView searchView;
    private static final String TAG = "HomeFragment";
    private boolean includeAdult = false;
    private DatabaseHelper myDb;
    private String username;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);


        recyclerRecent = view.findViewById(R.id.recycler_recent);
        recyclerTrendingMovies = view.findViewById(R.id.recycler_trending_movies);
        recyclerTrendingShows = view.findViewById(R.id.recycler_trending_shows);
        searchView = view.findViewById(R.id.search_view_home);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                Intent intent = new Intent(getContext(), SearchActivity.class);
                intent.putExtra("query", query);
                startActivity(intent);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });

        setupRecycler(recyclerRecent);
        setupRecycler(recyclerTrendingMovies);
        setupRecycler(recyclerTrendingShows);

        apiService = RetrofitClient.getClient().create(TmdbApi.class);
        myDb = new DatabaseHelper(getContext());

        SharedPreferences sp = getActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        username = sp.getString("username", null);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAdultContentSetting();
        loadTrendingMovies();
        loadTrendingShows();
    }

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

    private void setupRecycler(RecyclerView recyclerView) {
        recyclerView.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );
    }

    private void loadTrendingMovies() {
        Map<String, String> options = new HashMap<>();
        options.put("api_key", Constants.TMDB_API_KEY);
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
                            if (!includeAdult) {
                                movies = movies.stream().filter(show -> !show.isAdult()).collect(Collectors.toList());
                            }
                            recyclerTrendingMovies.setAdapter(new MovieAdapter(getContext(), movies));
                        }
                    }

                    @Override
                    public void onFailure(Call<Movie> call, Throwable t) { }
                });
    }

    private void loadTrendingShows() {
        Map<String, String> options = new HashMap<>();
        options.put("api_key", Constants.TMDB_API_KEY);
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
                            if (!includeAdult) {
                                shows = shows.stream().filter(show -> !show.isAdult()).collect(Collectors.toList());
                            }
                            recyclerTrendingShows.setAdapter(new TvShowAdapter(getContext(), shows));
                        }
                    }

                    @Override
                    public void onFailure(Call<TvShow> call, Throwable t) {
                        Log.e(TAG, "Failed to load trending shows", t);
                    }
                });
    }
}
