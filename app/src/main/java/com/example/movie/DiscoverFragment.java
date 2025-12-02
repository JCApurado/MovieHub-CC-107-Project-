package com.example.movie;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.SearchView;
import android.widget.TextView;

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

        SharedPreferences sp = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        username = sp.getString("username", null);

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

        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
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

        // Add "Remove Filter" as the first option
        String[] genreNames = new String[genres.size() + 1];
        genreNames[0] = "Remove Filter";
        int index = 1;
        for (String genre : genres.keySet()) {
            genreNames[index++] = genre;
        }

        // Custom adapter to apply font
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_list_item_1, genreNames) {
            @NonNull
            @Override
            public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                TextView textView = (TextView) super.getView(position, convertView, parent);
                textView.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.gantariregular));
                return textView;
            }
        };

        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setTitle("Select Genre")
                .setAdapter(adapter, (dialogInterface, which) -> {
                    if (which == 0) {
                        // Remove filter selected
                        if (isMovies) {
                            loadTrendingMovies(); // reload default trending
                        } else {
                            loadTrendingShows(); // reload default trending
                        }
                    } else {
                        // Genre selected
                        String selectedGenre = genreNames[which];
                        int genreId = genres.get(selectedGenre);
                        if (isMovies) {
                            loadMoviesByGenre(genreId);
                        } else {
                            loadShowsByGenre(genreId);
                        }
                    }
                })
                .create();

        dialog.show();

        // Set dialog background color
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#141414")));
        }

        // Set title font
        @SuppressLint("DiscouragedApi") TextView title = dialog.findViewById(requireContext().getResources()
                .getIdentifier("alertTitle", "id", "android"));
        if (title != null) {
            title.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.gantariregular));
        }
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
        options.put("sort_by", "popularity.desc");
        options.put("include_adult", String.valueOf(includeAdult));

        if (!includeAdult) {
            options.put("certification_country", "US");
            options.put("certification.lte", "PG-13");
        }

        apiService.getTrendingMovies(options)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<Movie> call, @NonNull Response<Movie> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Movie> movies = response.body().results;
                            recyclerTrendingMovies.setAdapter(
                                    new MovieAdapter(getContext(), movies, movie -> saveToRecentlyViewed(
                                            String.valueOf(movie.id),
                                            movie.title,
                                            movie.poster_path,
                                            "movie",
                                            movie.isAdult()
                                    ))
                            );
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Movie> call, @NonNull Throwable t) {
                    }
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
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<TvShow> call, @NonNull Response<TvShow> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<TvShow> shows = response.body().results;
                            recyclerTrendingShows.setAdapter(
                                    new TvShowAdapter(getContext(), shows, show -> saveToRecentlyViewed(
                                            String.valueOf(show.id),
                                            show.name,
                                            show.poster_path,
                                            "tv",
                                            show.isAdult()
                                    ))
                            );
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<TvShow> call, @NonNull Throwable t) {
                    }
                });
    }

    private void loadMoviesByGenre(int genreId) {
        apiService.getMoviesByGenre(Constants.TMDB_API_KEY, genreId)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<Movie> call, @NonNull Response<Movie> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Movie> movies = response.body().results;
                            recyclerTrendingMovies.setAdapter(
                                    new MovieAdapter(getContext(), movies, movie -> saveToRecentlyViewed(
                                            String.valueOf(movie.id),
                                            movie.title,
                                            movie.poster_path,
                                            "movie",
                                            movie.isAdult()
                                    ))
                            );

                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Movie> call, @NonNull Throwable t) {
                    }
                });


    }
    private void loadShowsByGenre(int genreId) {

        apiService.getShowsByGenre(Constants.TMDB_API_KEY, genreId)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<TvShow> call, @NonNull Response<TvShow> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<TvShow> shows = response.body().results;
                            recyclerTrendingShows.setAdapter(
                                    new TvShowAdapter(getContext(), shows, show -> saveToRecentlyViewed(
                                            String.valueOf(show.id),
                                            show.name,
                                            show.poster_path,
                                            "tv",
                                            show.isAdult()
                                    ))
                            );

                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<TvShow> call, @NonNull Throwable t) {
                    }
                });
    }

    private void saveToRecentlyViewed(String id, String title, String poster, String type, boolean isAdult) {
        SharedPreferences prefs = requireContext()
                .getSharedPreferences(getRecentPrefsName(), Context.MODE_PRIVATE);

        long timestamp = System.currentTimeMillis(); // used ONLY for sorting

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


