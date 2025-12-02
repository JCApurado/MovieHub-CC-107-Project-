package com.example.movie;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MediaOverview extends AppCompatActivity {

    private WebView webViewTrailer;

    ImageView backArrow, posterImage;
    TextView titleText, overviewText, releaseDateText, ratingText, genreText;
    RecyclerView actorList, reviewList;
    TmdbApi api;

    SearchView searchView;

    private Movie currentMovie = null;
    private TvShow currentTvShow = null;

    private ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_media_overview);

        // Setup real-time internet listener
        setupInstantInternetListener();

        // === FIND VIEWS ===
        posterImage = findViewById(R.id.poster_image);
        titleText = findViewById(R.id.title);
        overviewText = findViewById(R.id.overview);
        releaseDateText = findViewById(R.id.release_date);
        ratingText = findViewById(R.id.rating_text);
        genreText = findViewById(R.id.genre_text);
        actorList = findViewById(R.id.actor_list);
        View trailerContainer = findViewById(R.id.trailer_container);
        webViewTrailer = findViewById(R.id.webview_trailer);
        backArrow = findViewById(R.id.back_arrow);
        reviewList = findViewById(R.id.review_list);
        searchView = findViewById(R.id.search_view_overview);

        Button btnWillWatch = findViewById(R.id.btn_will_watch);
        View floatingButtonContainer = findViewById(R.id.floating_button_container);

        ViewCompat.setOnApplyWindowInsetsListener(floatingButtonContainer, (v, insets) -> {
            int bottomInset = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom;
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), bottomInset + 16); // optional extra 16dp for spacing
            return insets;
        });



        backArrow.setOnClickListener(v -> finish());

        // TRAILER VISIBLE
        trailerContainer.setVisibility(View.VISIBLE);

        setupWebView();

        String posterPath = getIntent().getStringExtra("poster_path");
        int movieId = getIntent().getIntExtra("movie_id", -1);
        int tvId = getIntent().getIntExtra("tv_id", -1);

        // Load poster
        if (posterPath != null) {
            Glide.with(this)
                    .load("https://image.tmdb.org/t/p/w500" + posterPath)
                    .placeholder(R.drawable.placeholder)
                    .into(posterImage);
        }

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                Intent intent = new Intent(MediaOverview.this, SearchActivity.class);
                intent.putExtra("query", query);
                startActivity(intent);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });


        actorList.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        reviewList.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));


        if (movieId != -1) {
            fetchMovieDetails(movieId);
            fetchMovieCredits(movieId);
            fetchMovieTrailer(movieId);
            fetchMovieReviews(movieId);
        } else if (tvId != -1) {
            fetchTVDetails(tvId);
            fetchTVCredits(tvId);
            fetchTVTrailer(tvId);
            fetchTvReviews(tvId);
            fetchTvReviews(tvId);
        }

        DatabaseHelper db = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String username = prefs.getString("username", "guest");
        boolean isGuest = username.equals("guest");

        if (isGuest) {
            btnWillWatch.setOnClickListener(v -> Toast.makeText(this, "Please login to save movie", Toast.LENGTH_SHORT).show());
        }

        if (!isGuest) {
            updateWillWatchButton(btnWillWatch, db, username, movieId, tvId);

            btnWillWatch.setOnClickListener(v -> {
                String title = titleText.getText().toString();
                String type;
                boolean isAdult = false;

                if (movieId > 0) {
                    type = "movie";
                    isAdult = currentMovie != null && currentMovie.isAdult();
                } else if (tvId > 0) {
                    type = "tv";
                    isAdult = currentTvShow != null && currentTvShow.isAdult();
                } else {
                    type = "unknown";
                }

                if (db.isAlreadySaved(username, movieId, tvId)) {
                    boolean removed = db.removeFromWillWatch(username, movieId, tvId);
                    if (removed) {
                        Toast.makeText(this, "Removed from Will Watch", Toast.LENGTH_SHORT).show();
                        btnWillWatch.setText("WILL WATCH");
                    } else {
                        Toast.makeText(this, "Failed to remove", Toast.LENGTH_SHORT).show();
                    }
                    return;
                }

                boolean added = db.addToWillWatch(username, movieId, tvId, title, posterPath, type, isAdult);
                if (added) {
                    Toast.makeText(this, "Added to Will Watch!", Toast.LENGTH_SHORT).show();
                    btnWillWatch.setText("WON'T WATCH");
                } else {
                    Toast.makeText(this, "Failed to save", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private void setupWebView() {
        WebSettings settings = webViewTrailer.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setUserAgentString(
                "Mozilla/5.0 (Linux; Android 14; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.6367.78 Mobile Safari/537.36"
        );

        webViewTrailer.setWebViewClient(new WebViewClient());
        webViewTrailer.setWebChromeClient(new WebChromeClient());
    }

    @SuppressLint("SetTextI18n")
    private void updateWillWatchButton(Button btn, DatabaseHelper db, String username, int movieId, int tvId) {
        if (db.isAlreadySaved(username, movieId, tvId)) {
            btn.setText("WON'T WATCH");
        } else {
            btn.setText("WILL WATCH");
        }
    }

    // ==================== INTERNET DETECTION ====================

    private void setupInstantInternetListener() {
        connectivityManager = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (connectivityManager == null) return;

        NetworkRequest networkRequest = new NetworkRequest.Builder().build();

        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onLost(@NonNull Network network) {
                runOnUiThread(() -> {
                    startActivity(new Intent(MediaOverview.this, NoInternetActivity.class));
                    finish();
                });
            }
        };

        connectivityManager.registerNetworkCallback(networkRequest, networkCallback);
    }

    private boolean isInternetAvailable() {
        if (connectivityManager == null) return false;

        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(connectivityManager.getActiveNetwork());
        return capabilities != null &&
                (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }

    @Override
    protected void onDestroy() {
        if (webViewTrailer != null) {
            webViewTrailer.destroy();
        }
        if (connectivityManager != null && networkCallback != null) {
            connectivityManager.unregisterNetworkCallback(networkCallback);
        }
        super.onDestroy();
    }


    // ==================== MOVIE DETAILS ====================
    private void fetchMovieDetails(int movieId) {
        api = RetrofitClient.getClient().create(TmdbApi.class);
        api.getMovieDetails(movieId, Constants.TMDB_API_KEY).enqueue(new Callback<>() {
            @SuppressLint({"SetTextI18n", "DefaultLocale"})
            @Override
            public void onResponse(@NonNull Call<Movie> call, @NonNull Response<Movie> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Movie movie = response.body();
                    titleText.setText(movie.getTitle());
                    overviewText.setText(movie.getOverview());
                    releaseDateText.setText("Release: " + movie.getReleaseDate());
                    ratingText.setText(String.format("%.1f/10", movie.getRating()));
                    currentMovie = movie;

                    if (movie.getGenres() != null && !movie.getGenres().isEmpty()) {
                        StringBuilder genreBuilder = new StringBuilder();
                        for (Genre genre : movie.getGenres()) {
                            genreBuilder.append(genre.getName()).append(", ");
                        }

                        String genreTextFinal = genreBuilder.substring(0, genreBuilder.length() - 2);
                        genreText.setText(genreTextFinal);
                    } else {
                        genreText.setText("N/A");
                    }

                    String url = "https://image.tmdb.org/t/p/w780" + movie.getPoster();
                    Glide.with(MediaOverview.this).load(url).into(posterImage);
                }
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onFailure(@NonNull Call<Movie> call, @NonNull Throwable t) {
                overviewText.setText("Failed to load movie details.");
            }
        });
    }

    // ==================== TV DETAILS ====================
    private void fetchTVDetails(int tvId) {
        api = RetrofitClient.getClient().create(TmdbApi.class);
        api.getTvDetails(tvId, Constants.TMDB_API_KEY).enqueue(new Callback<>() {
            @SuppressLint({"SetTextI18n", "DefaultLocale"})
            @Override
            public void onResponse(@NonNull Call<TvShow> call, @NonNull Response<TvShow> response) {
                if (response.isSuccessful() && response.body() != null) {
                    TvShow tvShow = response.body();
                    titleText.setText(tvShow.getName());
                    overviewText.setText(tvShow.getOverview());
                    releaseDateText.setText("Release: " + tvShow.getReleaseDate());
                    ratingText.setText(String.format("%.1f/10", tvShow.getRating()));
                    currentTvShow = tvShow;

                    if (tvShow.getGenres() != null && !tvShow.getGenres().isEmpty()) {
                        StringBuilder genreBuilder = new StringBuilder();
                        for (Genre genre : tvShow.getGenres()) {
                            genreBuilder.append(genre.getName()).append(", ");
                        }

                        String genreTextFinal = genreBuilder.substring(0, genreBuilder.length() - 2);
                        genreText.setText(genreTextFinal);
                    } else {
                        genreText.setText("N/A");
                    }

                    String url = "https://image.tmdb.org/t/p/w780" + tvShow.getPoster();
                    Glide.with(MediaOverview.this).load(url).into(posterImage);
                }
            }

            @SuppressLint("SetTextI18n")
            @Override
            public void onFailure(@NonNull Call<TvShow> call, @NonNull Throwable t) {
                overviewText.setText("Failed to load show details.");
            }
        });
    }

    // ==================== CREDITS ====================
    private void fetchMovieCredits(int movieId) {
        api.getMovieCredits(movieId, Constants.TMDB_API_KEY).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<Cast> call, @NonNull Response<Cast> response) {
                if (response.isSuccessful() && response.body() != null) {
                    actorList.setAdapter(new ActorAdapter(MediaOverview.this, response.body().getCast()));
                }
            }

            @Override
            public void onFailure(@NonNull Call<Cast> call, @NonNull Throwable t) {
            }
        });
    }

    private void fetchTVCredits(int tvId) {
        api.getTvCredits(tvId, Constants.TMDB_API_KEY).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<Cast> call, @NonNull Response<Cast> response) {
                if (response.isSuccessful() && response.body() != null) {
                    actorList.setAdapter(new ActorAdapter(MediaOverview.this, response.body().getCast()));
                }
            }

            @Override
            public void onFailure(@NonNull Call<Cast> call, @NonNull Throwable t) {
            }
        });
    }

    // ==================== TRAILER — ALWAYS VISIBLE & PERFECT ====================
    private void fetchMovieTrailer(int movieId) {
        api = RetrofitClient.getClient().create(TmdbApi.class);
        api.getMovieVideos(movieId, Constants.TMDB_API_KEY).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<Video> call, @NonNull Response<Video> response) {
                loadBestTrailer(response);
            }

            @Override
            public void onFailure(@NonNull Call<Video> call, @NonNull Throwable t) {
                loadPlaceholder(); // still looks good
            }
        });
    }

    private void fetchTVTrailer(int tvId) {
        api = RetrofitClient.getClient().create(TmdbApi.class);
        api.getTvVideos(tvId, Constants.TMDB_API_KEY).enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<Video> call, @NonNull Response<Video> response) {
                loadBestTrailer(response);
            }

            @Override
            public void onFailure(@NonNull Call<Video> call, @NonNull Throwable t) {
                loadPlaceholder();
            }
        });
    }

    private void loadBestTrailer(Response<Video> response) {
        String videoId = null;

        if (response.isSuccessful() && response.body() != null && response.body().getResults() != null) {
            for (Video.VideoResult v : response.body().getResults()) {
                if ("YouTube".equalsIgnoreCase(v.getSite())
                        && "Trailer".equalsIgnoreCase(v.getType()) // filter for trailer
                        && v.getKey() != null && !v.getKey().isEmpty()) {
                    videoId = v.getKey();
                    Log.d("TRAILER", "Found trailer → " + v.getName() + " (" + videoId + ")");
                    break;
                }
            }
        }

        if (videoId != null) {
            playYouTubeTrailer(videoId);
        } else {
            loadPlaceholder();
        }
    }

    private void playYouTubeTrailer(String videoId) {
        if (videoId == null || videoId.isEmpty()) return;

        // Remove &color=white and use minimal params
        String url = "https://www.youtube.com/embed/" + videoId +
                "?autoplay=1" +
                "&playsinline=1" +
                "&rel=0" +
                "&modestbranding=1" +
                "&iv_load_policy=3" +
                "&fs=1" +
                "&controls=1";

        webViewTrailer.loadUrl(url);
        Log.d("TRAILER", "Now playing: https://youtu.be/" + videoId);
    }

    private void loadPlaceholder() {
        webViewTrailer.loadUrl("about:blank"); // clean black screen
        Log.d("TRAILER", "No trailer found — showing clean placeholder");
    }

    // ==================== REVIEWS ====================

    private void fetchMovieReviews(int movieId) {
        api.getMovieReviews(movieId, Constants.TMDB_API_KEY)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<Review> call, @NonNull Response<Review> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            reviewList.setAdapter(
                                    new ReviewAdapter(response.body().getResults())
                            );
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Review> call, @NonNull Throwable t) {
                        Log.e("REVIEWS", "Failed to load movie reviews");
                    }
                });
    }

    private void fetchTvReviews(int tvId) {
        api.getTvReviews(tvId, Constants.TMDB_API_KEY)
                .enqueue(new Callback<>() {
                    @Override
                    public void onResponse(@NonNull Call<Review> call, @NonNull Response<Review> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            reviewList.setAdapter(
                                    new ReviewAdapter(response.body().getResults())
                            );
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<Review> call, @NonNull Throwable t) {
                        Log.e("REVIEWS", "Failed to load tv reviews");
                    }
                });
    }


}