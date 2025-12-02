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

import androidx.annotation.NonNull;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SearchView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private final android.os.Handler upcomingHandler = new android.os.Handler();
    private Runnable upcomingRunnable;
    RecyclerView recyclerRecent, recyclerTrendingMovies, recyclerTrendingShows;
    TmdbApi apiService;
    SearchView searchView;
    private static final String TAG = "HomeFragment";
    private boolean includeAdult = false;
    private DatabaseHelper myDb;
    private String username;

    ImageView trailerImage, posterImage;
    TextView upcomingTitle, upcomingYear, upcomingGenre, upcomingRating, trailerText;



    LinearLayout recentlyViewed;
    Button btnClearRecent;



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);


        trailerImage = view.findViewById(R.id.trailer_image);
        posterImage = view.findViewById(R.id.poster);

        upcomingTitle = view.findViewById(R.id.upcoming_title);
        upcomingYear = view.findViewById(R.id.upcoming_year);
        upcomingGenre = view.findViewById(R.id.upcoming_genre);
        upcomingRating = view.findViewById(R.id.upcoming_rating_tmdb);
        trailerText = view.findViewById(R.id.trailer_text);


        recyclerRecent = view.findViewById(R.id.recycler_recent);
        recyclerTrendingMovies = view.findViewById(R.id.recycler_trending_movies);
        recyclerTrendingShows = view.findViewById(R.id.recycler_trending_shows);
        searchView = view.findViewById(R.id.search_view_home);
        recentlyViewed = view.findViewById(R.id.recently_viewed);

        btnClearRecent = view.findViewById(R.id.btn_clear_recent);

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

        btnClearRecent.setOnClickListener(v -> {
            androidx.appcompat.app.AlertDialog dialog = new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                    .setTitle("CLEAR RECENTLY VIEWED")
                    .setMessage("Are you sure you want to clear your viewing history?")
                    .setPositiveButton("YES", (dialogInterface, which) -> {
                        SharedPreferences prefs = requireContext()
                                .getSharedPreferences("recent_views", Context.MODE_PRIVATE);
                        prefs.edit().clear().apply();

                        recyclerRecent.setAdapter(
                                new RecentlyViewedAdapter(getContext(),
                                        new java.util.ArrayList<>(), null)
                        );

                        recentlyViewed.setVisibility(View.GONE);

                    })
                    .setNegativeButton("CANCEL", null)
                    .show();

            // Set dialog background color
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.parseColor("#141414")));
            }

            // Set custom font for title and message
            @SuppressLint("DiscouragedApi") TextView title = dialog.findViewById(requireContext().getResources().getIdentifier("alertTitle", "id", "android"));
            TextView message = dialog.findViewById(android.R.id.message);
            if (title != null) title.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.gantariregular));
            if (message != null) message.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.gantariregular));

            // Set buttons font and optional background
            Button positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            Button negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);

            if (positiveButton != null) {
                positiveButton.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.gantariregular));
            }

            if (negativeButton != null) {
                negativeButton.setTypeface(ResourcesCompat.getFont(requireContext(), R.font.gantariregular));
            }
        });

        SharedPreferences sp = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        username = sp.getString("username", null);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAdultContentSetting();
        loadTrendingMovies();
        loadTrendingShows();
        loadRecentlyViewed();
        startUpcomingAutoChange();
    }

    @Override
    public void onPause() {
        super.onPause();
        stopUpcomingAutoChange();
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
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<Movie> call, @NonNull Response<Movie> response) {
                        if (response.isSuccessful()) {
                            assert response.body() != null;
                            List<Movie> movies = response.body().results;
                            if (!includeAdult) {
                                movies = movies.stream().filter(show -> !show.isAdult()).collect(Collectors.toList());
                            }
                            recyclerTrendingMovies.setAdapter(
                                    new MovieAdapter(getContext(), movies, movie -> {

                                        saveToRecentlyViewed(
                                                String.valueOf(movie.id),
                                                movie.title,
                                                movie.poster_path,
                                                "movie",
                                                movie.isAdult()
                                        );

                                        loadRecentlyViewed();
                                    })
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
        options.put("include_adult", String.valueOf(includeAdult));

        if (!includeAdult) {
            options.put("certification_country", "US");
            options.put("certification.lte", "PG-13");
        }

        apiService.getTrendingShows(options)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<TvShow> call, @NonNull Response<TvShow> response) {
                        if (response.isSuccessful()) {
                            assert response.body() != null;
                            List<TvShow> shows = response.body().results;
                            if (!includeAdult) {
                                shows = shows.stream().filter(show -> !show.isAdult()).collect(Collectors.toList());
                            }
                            recyclerTrendingShows.setAdapter(
                                    new TvShowAdapter(getContext(), shows, show -> {

                                        saveToRecentlyViewed(
                                                String.valueOf(show.id),
                                                show.name,
                                                show.poster_path,
                                                "show",
                                                show.isAdult()
                                        );

                                        loadRecentlyViewed();
                                    })
                            );
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<TvShow> call, @NonNull Throwable t) {
                        Log.e(TAG, "Failed to load trending shows", t);
                    }
                });
    }


    // Update this method signature and implementation
    private void saveToRecentlyViewed(String id, String title, String poster, String type, boolean isAdult) {
        SharedPreferences prefs = requireContext()
                .getSharedPreferences(getRecentPrefsName(), Context.MODE_PRIVATE);

        long timestamp = System.currentTimeMillis();

        SharedPreferences.Editor editor = prefs.edit();
        // Format: Title | Poster | Timestamp | Type | Adult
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




    private void loadRecentlyViewed() {

        SharedPreferences prefs = requireContext()
                .getSharedPreferences(getRecentPrefsName(), Context.MODE_PRIVATE);

        Map<String, ?> all = prefs.getAll();
        List<RecentlyViewedItem> recentList = new ArrayList<>();

        for (Map.Entry<String, ?> entry : all.entrySet()) {
            String value = entry.getValue().toString();
            String[] data = value.split("\\|");

            if (data.length < 5) continue; // Safety


            boolean isAdult = Boolean.parseBoolean(data[4]);

            if (!includeAdult && isAdult) continue;

            RecentlyViewedItem item = new RecentlyViewedItem();
            item.id = Integer.parseInt(entry.getKey());
            item.title = data[0];
            item.poster_path = data[1];
            item.timestamp = Long.parseLong(data[2]);
            item.type = data[3]; // "movie" or "tv"

            recentList.add(item);
        }

        // ✅ Sort by newest first
        recentList.sort((a, b) ->
                Long.compare(b.timestamp, a.timestamp));

        RecentlyViewedAdapter adapter = new RecentlyViewedAdapter(
                getContext(),
                recentList,
                item -> {

                    Intent intent = new Intent(getContext(), MediaOverview.class);

                    if (item.type.equals("movie")) {
                        intent.putExtra("movie_id", item.id);
                    } else {
                        intent.putExtra("tv_id", item.id);
                    }

                    intent.putExtra("poster_path", item.poster_path);
                    intent.putExtra("title", item.title);

                    startActivity(intent);
                }
        );

        recyclerRecent.setAdapter(adapter);

        if (recentList.isEmpty()) {
            recentlyViewed.setVisibility(View.GONE);
        } else {
            recentlyViewed.setVisibility(View.VISIBLE);
        }
    }

    private void startUpcomingAutoChange() {
        upcomingRunnable = new Runnable() {
            @Override
            public void run() {
                loadRandomUpcoming();
                upcomingHandler.postDelayed(this, 5000);
            }
        };

        upcomingHandler.post(upcomingRunnable); // Start immediately
    }

    private void stopUpcomingAutoChange() {
        if (upcomingRunnable != null) {
            upcomingHandler.removeCallbacks(upcomingRunnable);
        }
    }



    private void loadRandomUpcoming() {
        boolean pickMovie = Math.random() < 0.5;

        if (pickMovie) {
            apiService.getUpcomingMovies(Constants.TMDB_API_KEY)
                    .enqueue(new Callback<>() {
                        @Override
                        public void onResponse(@NonNull Call<Movie> call, @NonNull Response<Movie> response) {
                            if (response.isSuccessful()) {
                                assert response.body() != null;
                                List<Movie> list = response.body().results;
                                Movie item = list.get((int) (Math.random() * list.size()));
                                displayUpcomingMovie(item);
                            }
                        }

                        @Override
                        public void onFailure(@NonNull Call<Movie> call, @NonNull Throwable t) {
                        }
                    });
        } else {
            apiService.getUpcomingShows(Constants.TMDB_API_KEY)
                    .enqueue(new Callback<>() {
                        @Override
                        public void onResponse(@NonNull Call<TvShow> call, @NonNull Response<TvShow> response) {
                            if (response.isSuccessful()) {
                                assert response.body() != null;
                                List<TvShow> list = response.body().results;
                                TvShow item = list.get((int) (Math.random() * list.size()));
                                displayUpcomingShow(item);
                            }
                        }

                        @Override
                        public void onFailure(@NonNull Call<TvShow> call, @NonNull Throwable t) {
                        }
                    });
        }
    }

    private void displayUpcomingMovie(Movie movie) {
        if (!isAdded()) return;

        Glide.with(requireContext())
                .load("https://image.tmdb.org/t/p/w500" + movie.poster_path)
                .into(posterImage);


        Glide.with(requireContext()).clear(trailerImage);
        trailerImage.setImageDrawable(null);

        apiService.getMovieDetails(movie.id, Constants.TMDB_API_KEY)
                .enqueue(new Callback<>() {
                    @SuppressLint("DefaultLocale")
                    @Override
                    public void onResponse(@NonNull Call<Movie> call, @NonNull Response<Movie> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            Movie movieDetails = response.body();

                            upcomingTitle.setText(movieDetails.getTitle());
                            upcomingYear.setText(movieDetails.getReleaseDate());
                            upcomingRating.setText(String.format("%.1f/10", movieDetails.getRating()));

                            if (movieDetails.getGenres() != null &&
                                    !movieDetails.getGenres().isEmpty()) {

                                StringBuilder genreBuilder = new StringBuilder();

                                for (Genre genre : movieDetails.getGenres()) {
                                    genreBuilder.append(genre.getName()).append(", ");
                                }

                                String genreTextFinal =
                                        genreBuilder.substring(0, genreBuilder.length() - 2);

                                upcomingGenre.setText(genreTextFinal);

                            } else {
                                upcomingGenre.setText("N/A");
                            }
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Movie> call, @NonNull Throwable t) {
                        upcomingGenre.setText("N/A");
                    }
                });

        apiService.getMovieVideos(movie.id, Constants.TMDB_API_KEY)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<Video> call, @NonNull Response<Video> response) {
                        if (!isAdded()) return;

                        String key = null;

                        if (response.isSuccessful() &&
                                response.body() != null &&
                                response.body().getResults() != null &&
                                !response.body().getResults().isEmpty()) {

                            for (Video.VideoResult video : response.body().getResults()) {
                                if ("YouTube".equalsIgnoreCase(video.getSite()) &&
                                        "Trailer".equalsIgnoreCase(video.getType())) {

                                    key = video.getKey();
                                    break;
                                }
                            }

                            if (key != null) {
                                String thumbUrl = "https://img.youtube.com/vi/" + key + "/hqdefault.jpg";

                                Glide.with(requireContext())
                                        .load(thumbUrl)
                                        .into(trailerImage);

                                trailerText.setVisibility(View.GONE);
                            } else {
                                trailerText.bringToFront();
                                trailerText.setVisibility(View.VISIBLE);
                                trailerImage.setImageDrawable(null);
                            }

                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Video> call, @NonNull Throwable t) {
                        Log.e(TAG, "Trailer load failed", t);
                        if (!isAdded()) return;
                        trailerText.bringToFront();
                        trailerText.setVisibility(View.VISIBLE);
                        trailerImage.setImageDrawable(null);
                    }
                });

        // Open MediaOverview when clicking poster or trailer
        View.OnClickListener openMediaOverview = v -> {
            Intent intent = new Intent(getContext(), MediaOverview.class);
            intent.putExtra("movie_id", movie.id);
            intent.putExtra("poster_path", movie.poster_path);
            intent.putExtra("title", movie.title);
            startActivity(intent);
        };

        posterImage.setOnClickListener(openMediaOverview);
        trailerImage.setOnClickListener(openMediaOverview);

    }


    private void displayUpcomingShow(TvShow tv) {
        if (!isAdded()) return;

        // ✅ Load Poster with Glide
        Glide.with(requireContext())
                .load("https://image.tmdb.org/t/p/w500" + tv.poster_path)
                .into(posterImage);


        Glide.with(requireContext()).clear(trailerImage);
        trailerImage.setImageDrawable(null);


        apiService.getTvDetails(tv.id, Constants.TMDB_API_KEY)
                .enqueue(new Callback<>() {
                    @SuppressLint("DefaultLocale")
                    @Override
                    public void onResponse(@NonNull Call<TvShow> call, @NonNull Response<TvShow> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            TvShow tvDetails = response.body();

                            upcomingTitle.setText(tv.getName());
                            upcomingYear.setText(tv.getReleaseDate());
                            upcomingRating.setText(String.format("%.1f/10", tv.getRating()));

                            if (tvDetails.getGenres() != null &&
                                    !tvDetails.getGenres().isEmpty()) {

                                StringBuilder genreBuilder = new StringBuilder();

                                for (Genre genre : tvDetails.getGenres()) {
                                    genreBuilder.append(genre.getName()).append(", ");
                                }

                                String genreTextFinal =
                                        genreBuilder.substring(0, genreBuilder.length() - 2);

                                upcomingGenre.setText(genreTextFinal);

                            } else {
                                upcomingGenre.setText("N/A");
                            }
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<TvShow> call, @NonNull Throwable t) {
                        upcomingGenre.setText("N/A");
                    }
                });

        apiService.getTvVideos(tv.id, Constants.TMDB_API_KEY)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<Video> call, @NonNull Response<Video> response) {
                        if (!isAdded()) return;

                        String key = null;

                        if (response.isSuccessful() &&
                                response.body() != null &&
                                response.body().getResults() != null &&
                                !response.body().getResults().isEmpty()) {


                            for (Video.VideoResult video : response.body().getResults()) {
                                if ("YouTube".equalsIgnoreCase(video.getSite()) &&
                                        "Trailer".equalsIgnoreCase(video.getType())) {

                                    key = video.getKey();
                                    break;
                                }
                            }

                            if (key != null) {
                                String thumbUrl = "https://img.youtube.com/vi/" + key + "/hqdefault.jpg";

                                Glide.with(requireContext())
                                        .load(thumbUrl)
                                        .into(trailerImage);

                                trailerText.setVisibility(View.GONE);
                            } else {
                                trailerText.bringToFront();
                                trailerText.setVisibility(View.VISIBLE);
                                trailerImage.setImageDrawable(null);
                            }


                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Video> call, @NonNull Throwable t) {
                        Log.e(TAG, "Trailer load failed", t);
                        if (!isAdded()) return;
                        trailerText.bringToFront();
                        trailerText.setVisibility(View.VISIBLE);
                        trailerImage.setImageDrawable(null);
                    }
                });

        // Open MediaOverview when clicking poster or trailer
        View.OnClickListener openMediaOverview = v -> {
            Intent intent = new Intent(getContext(), MediaOverview.class);
            intent.putExtra("tv_id", tv.id);
            intent.putExtra("poster_path", tv.poster_path);
            intent.putExtra("title", tv.getName());
            startActivity(intent);
        };

        posterImage.setOnClickListener(openMediaOverview);
        trailerImage.setOnClickListener(openMediaOverview);

    }






}
