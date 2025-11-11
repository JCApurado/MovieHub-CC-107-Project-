package com.example.movie;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DiscoverFragment extends Fragment {

    private static final String TAG = "DiscoverFragment";
    private RecyclerView recyclerTrendingMovies, recyclerTrendingShows;
    private TmdbApi apiService;
    private boolean includeAdult = false;
    private DatabaseHelper myDb;
    private String username;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_discover, container, false);

        recyclerTrendingMovies = view.findViewById(R.id.trending_movie);
        recyclerTrendingShows = view.findViewById(R.id.trending_shows);
        filterMoviesIcon = view.findViewById(R.id.filter_movies_icon);
        filterShowsIcon = view.findViewById(R.id.filter_shows_icon);
        searchView = view.findViewById(R.id.search_view);

        setupRecycler(recyclerTrendingMovies);
        setupRecycler(recyclerTrendingShows);

        apiService = RetrofitClient.getClient().create(TmdbApi.class);
        myDb = new DatabaseHelper(getContext());

        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        username = sharedPreferences.getString("username", null);

        filterMoviesIcon.setOnClickListener(v -> showGenreDialog(true));
        filterShowsIcon.setOnClickListener(v -> showGenreDialog(false));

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

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAdultContentSetting();
        loadMovies();
        loadTrendingShows();
    }

    private void loadAdultContentSetting() {
        if (username != null) {
            try (Cursor cursor = myDb.getUserData(username)) {
                if (cursor.moveToFirst()) {
                    int adultContentIndex = cursor.getColumnIndex(DatabaseHelper.COL_8);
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
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
    }

    private void loadMovies() {
        Map<String, String> options = new HashMap<>();
        options.put("api_key", Constants.TMDB_API_KEY);
        options.put("sort_by", "popularity.desc");
        options.put("include_adult", String.valueOf(includeAdult));

        if (!includeAdult) {
            options.put("certification_country", "US");
            options.put("certification.lte", "PG-13");
        }

        apiService.getDiscoverMovies(options)
                .enqueue(new Callback<Movie>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Movie> movies = response.body().results;
                            recyclerTrendingMovies.setAdapter(new MovieAdapter(getContext(), movies));
                        }
                    }

                    @Override
                    public void onFailure(Call<Movie> call, Throwable t) {
                        Log.e(TAG, "Failed to load movies", t);
                    }
                });
    }

    private void loadTrendingShows() {
        apiService.getTrendingShows(Constants.TMDB_API_KEY, includeAdult)
                .enqueue(new Callback<Movie>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Movie> shows = response.body().results;
                            if (!includeAdult) {
                                shows = shows.stream().filter(show -> !show.isAdult()).collect(Collectors.toList());
                            }
                            recyclerTrendingShows.setAdapter(new MovieAdapter(getContext(), shows));
                        }
                    }

                    @Override
                    public void onFailure(Call<Movie> call, Throwable t) {
                        Log.e(TAG, "Failed to load trending shows", t);
                    }
                });
    }
}
