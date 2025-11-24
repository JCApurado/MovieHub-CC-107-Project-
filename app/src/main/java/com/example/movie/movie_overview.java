package com.example.movie;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class movie_overview extends AppCompatActivity {

    private WebView webViewTrailer;
    private View trailerContainer;

    ImageView backArrow, posterImage;
    TextView titleText, overviewText, releaseDateText, ratingText;
    RecyclerView actorList;
    TmdbApi api;

    private Movie currentMovie = null;
    private TvShow currentTvShow = null;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_movie_overview);

        // === FIND VIEWS ===
        posterImage = findViewById(R.id.poster_image);
        titleText = findViewById(R.id.title);
        overviewText = findViewById(R.id.overview);
        releaseDateText = findViewById(R.id.release_date);
        ratingText = findViewById(R.id.rating_text);
        actorList = findViewById(R.id.actor_list);
        trailerContainer = findViewById(R.id.trailer_container);
        webViewTrailer = findViewById(R.id.webview_trailer);
        backArrow = findViewById(R.id.back_arrow);

        Button btnWillWatch = findViewById(R.id.btn_will_watch);

        backArrow.setOnClickListener(v -> finish());

        // TRAILER ALWAYS VISIBLE — YOU ASKED FOR THIS
        trailerContainer.setVisibility(View.VISIBLE);

        setupWebView();

        String posterPath = getIntent().getStringExtra("poster_path");
        int movieId = getIntent().getIntExtra("movie_id", -1);
        int tvId = getIntent().getIntExtra("tv_id", -1);



        // Load poster from intent
        if (posterPath != null) {
            Glide.with(this)
                    .load("https://image.tmdb.org/t/p/w500" + posterPath)
                    .placeholder(R.drawable.placeholder)
                    .into(posterImage);
        }

        actorList.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        if (movieId != -1) {
            fetchMovieDetails(movieId);
            fetchMovieCredits(movieId);
            fetchMovieTrailer(movieId);
        } else if (tvId != -1) {
            fetchTVDetails(tvId);
            fetchTVCredits(tvId);
            fetchTVTrailer(tvId);
        }



        DatabaseHelper db = new DatabaseHelper(this);
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String username = prefs.getString("username", "guest");
        boolean isGuest = username.equals("guest");

        if (isGuest) {
            btnWillWatch.setOnClickListener(v -> {
                Toast.makeText(this, "Please login to save movie", Toast.LENGTH_SHORT).show();
            });
        }

        // Initial button state
        if (!isGuest) {
            updateWillWatchButton(btnWillWatch, db, username, movieId, tvId);

            btnWillWatch.setOnClickListener(v -> {
                String title = titleText.getText().toString();
                String type;
                boolean isAdult = false; // default

                // Determine type
                if (movieId > 0) {
                    type = "movie";
                    isAdult = currentMovie != null && currentMovie.isAdult(); // from TMDB response
                } else if (tvId > 0) {
                    type = "tv";
                    isAdult = currentTvShow != null && currentTvShow.isAdult(); // from TMDB response
                } else {
                    type = "unknown";
                }

                // If already saved → REMOVE IT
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

                // If NOT saved → ADD IT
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

    private void updateWillWatchButton(Button btn, DatabaseHelper db, String username, int movieId, int tvId) {
        if (db.isAlreadySaved(username, movieId, tvId)) {
            btn.setText("WON'T WATCH");
        } else {
            btn.setText("WILL WATCH");
        }
    }


    // ==================== MOVIE DETAILS ====================
    private void fetchMovieDetails(int movieId) {
        api = RetrofitClient.getClient().create(TmdbApi.class);
        api.getMovieDetails(movieId, Constants.TMDB_API_KEY).enqueue(new Callback<Movie>() {
            @Override
            public void onResponse(Call<Movie> call, Response<Movie> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Movie movie = response.body();
                    titleText.setText(movie.getTitle());
                    overviewText.setText(movie.getOverview());
                    releaseDateText.setText("Release: " + movie.getReleaseDate());
                    ratingText.setText(String.format("%.1f/10", movie.getRating()));
                    currentMovie = movie;

                    String url = "https://image.tmdb.org/t/p/w780" + movie.getPoster();
                    Glide.with(movie_overview.this).load(url).into(posterImage);
                }
            }

            @Override
            public void onFailure(Call<Movie> call, Throwable t) {
                overviewText.setText("Failed to load movie details.");
            }
        });
    }

    // ==================== TV DETAILS ====================
    private void fetchTVDetails(int tvId) {
        api = RetrofitClient.getClient().create(TmdbApi.class);
        api.getTvDetails(tvId, Constants.TMDB_API_KEY).enqueue(new Callback<TvShow>() {
            @Override
            public void onResponse(Call<TvShow> call, Response<TvShow> response) {
                if (response.isSuccessful() && response.body() != null) {
                    TvShow tvShow = response.body();
                    titleText.setText(tvShow.getName());
                    overviewText.setText(tvShow.getOverview());
                    releaseDateText.setText("Release: " + tvShow.getReleaseDate());
                    ratingText.setText(String.format("%.1f/10", tvShow.getRating()));
                    currentTvShow = tvShow;

                    String url = "https://image.tmdb.org/t/p/w780" + tvShow.getPoster();
                    Glide.with(movie_overview.this).load(url).into(posterImage);
                }
            }

            @Override
            public void onFailure(Call<TvShow> call, Throwable t) {
                overviewText.setText("Failed to load show details.");
            }
        });
    }

    // ==================== CREDITS ====================
    private void fetchMovieCredits(int movieId) {
        api.getMovieCredits(movieId, Constants.TMDB_API_KEY).enqueue(new Callback<Cast>() {
            @Override
            public void onResponse(Call<Cast> call, Response<Cast> response) {
                if (response.isSuccessful() && response.body() != null) {
                    actorList.setAdapter(new ActorAdapter(movie_overview.this, response.body().getCast()));
                }
            }
            @Override public void onFailure(Call<Cast> call, Throwable t) {}
        });
    }

    private void fetchTVCredits(int tvId) {
        api.getTvCredits(tvId, Constants.TMDB_API_KEY).enqueue(new Callback<Cast>() {
            @Override
            public void onResponse(Call<Cast> call, Response<Cast> response) {
                if (response.isSuccessful() && response.body() != null) {
                    actorList.setAdapter(new ActorAdapter(movie_overview.this, response.body().getCast()));
                }
            }
            @Override public void onFailure(Call<Cast> call, Throwable t) {}
        });
    }

    // ==================== TRAILER — ALWAYS VISIBLE & PERFECT ====================
    private void fetchMovieTrailer(int movieId) {
        api = RetrofitClient.getClient().create(TmdbApi.class);
        api.getMovieVideos(movieId, Constants.TMDB_API_KEY).enqueue(new Callback<Video>() {
            @Override
            public void onResponse(Call<Video> call, Response<Video> response) {
                loadBestTrailer(response);
            }
            @Override
            public void onFailure(Call<Video> call, Throwable t) {
                loadPlaceholder(); // still looks good
            }
        });
    }

    private void fetchTVTrailer(int tvId) {
        api = RetrofitClient.getClient().create(TmdbApi.class);
        api.getTvVideos(tvId, Constants.TMDB_API_KEY).enqueue(new Callback<Video>() {
            @Override
            public void onResponse(Call<Video> call, Response<Video> response) {
                loadBestTrailer(response);
            }
            @Override
            public void onFailure(Call<Video> call, Throwable t) {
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

    // ==================== LIFECYCLE ====================

    @Override
    protected void onDestroy() {
        if (webViewTrailer != null) {
            webViewTrailer.destroy();
        }
        super.onDestroy();
    }
}