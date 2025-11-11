package com.example.movie;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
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

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.SearchView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DiscoverFragment extends Fragment {

    RecyclerView recyclerTrendingMovies, recyclerTrendingShows;
    TmdbApi apiService;
    ImageView filterMoviesIcon, filterShowsIcon;
    SearchView searchView;

    private Map<String, Integer> movieGenres;
    private Map<String, Integer> tvShowGenres;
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

        initializeGenres();
        loadTrendingMovies();
        loadTrendingShows();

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

    private void initializeGenres() {
        movieGenres = new HashMap<>();
        movieGenres.put("Action", 28);
        movieGenres.put("Adventure", 12);
        movieGenres.put("Animation", 16);
        movieGenres.put("Comedy", 35);
        movieGenres.put("Crime", 80);
        movieGenres.put("Documentary", 99);
        movieGenres.put("Drama", 18);
        movieGenres.put("Family", 10751);
        movieGenres.put("Fantasy", 14);
        movieGenres.put("History", 36);
        movieGenres.put("Horror", 27);
        movieGenres.put("Music", 10402);
        movieGenres.put("Mystery", 9648);
        movieGenres.put("Romance", 10749);
        movieGenres.put("Science Fiction", 878);
        movieGenres.put("TV Movie", 10770);
        movieGenres.put("Thriller", 53);
        movieGenres.put("War", 10752);
        movieGenres.put("Western", 37);

        tvShowGenres = new HashMap<>();
        tvShowGenres.put("Action & Adventure", 10759);
        tvShowGenres.put("Animation", 16);
        tvShowGenres.put("Comedy", 35);
        tvShowGenres.put("Crime", 80);
        tvShowGenres.put("Documentary", 99);
        tvShowGenres.put("Drama", 18);
        tvShowGenres.put("Family", 10751);
        tvShowGenres.put("Kids", 10762);
        tvShowGenres.put("Mystery", 9648);
        tvShowGenres.put("News", 10763);
        tvShowGenres.put("Reality", 10764);
        tvShowGenres.put("Sci-Fi & Fantasy", 10765);
        tvShowGenres.put("Soap", 10766);
        tvShowGenres.put("Talk", 10767);
        tvShowGenres.put("War & Politics", 10768);
        tvShowGenres.put("Western", 37);
    }


    private void showGenreDialog(final boolean isMovies) {
        final Map<String, Integer> genres = isMovies ? movieGenres : tvShowGenres;
        final String[] genreNames = genres.keySet().toArray(new String[0]);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setTitle("Select Genre");
        builder.setItems(genreNames, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String selectedGenre = genreNames[which];
                int genreId = genres.get(selectedGenre);
                if (isMovies) {
                    loadMoviesByGenre(genreId);
                } else {
                    loadShowsByGenre(genreId);
                }
            }
        });
        builder.show();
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
        recyclerView.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );
    }

    private void loadTrendingMovies() {
        apiService.getTrendingMovies(Constants.TMDB_API_KEY)
                .enqueue(new Callback<MovieResponse>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Movie> movies = response.body().results;
                            recyclerTrendingMovies.setAdapter(new MovieAdapter(getContext(), movies));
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
                        if (response.isSuccessful() && response.body() != null) {
                            List<Movie> shows = response.body().results;
                            recyclerTrendingShows.setAdapter(new MovieAdapter(getContext(), shows));
                        }
                    }

                    @Override
                    public void onFailure(Call<MovieResponse> call, Throwable t) { }
                });
    }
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
    private void loadMoviesByGenre(int genreId) {
        apiService.getMoviesByGenre(Constants.TMDB_API_KEY, genreId)
                .enqueue(new Callback<MovieResponse>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Movie> movies = response.body().results;
                            recyclerTrendingMovies.setAdapter(new MovieAdapter(getContext(), movies));
                        }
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
                    @Override
                    public void onFailure(Call<MovieResponse> call, Throwable t) { }
                });
    }

    private void loadShowsByGenre(int genreId) {
        apiService.getShowsByGenre(Constants.TMDB_API_KEY, genreId)
                .enqueue(new Callback<MovieResponse>() {
                    @Override
                    public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Movie> shows = response.body().results;
                            recyclerTrendingShows.setAdapter(new MovieAdapter(getContext(), shows));
                        }
                    }

                    @Override
                    public void onFailure(Call<MovieResponse> call, Throwable t) { }
                });
    }
}
