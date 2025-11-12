package com.example.movie;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class movie_overview extends AppCompatActivity {

    private ImageView posterImage;
    private TextView titleText, yearText, genreText, ratingText, overviewText;
    private WebView trailerWebView;

    private final String API_KEY = "35befdce94ee3c9701aa0549fbfa5e83"; // Replace with your actual TMDB API key

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_movie_overview);

        posterImage = findViewById(R.id.poster_image);
        titleText = findViewById(R.id.title_text);
        yearText = findViewById(R.id.year_text);
        genreText = findViewById(R.id.genre_text);
        ratingText = findViewById(R.id.rating_text);
        overviewText = findViewById(R.id.overview_text);
        trailerWebView = findViewById(R.id.trailer_webview);

        int movieId = getIntent().getIntExtra("movie_id", -1);
        String title = getIntent().getStringExtra("title");
        String posterUrl = getIntent().getStringExtra("poster_path");
        String year = getIntent().getStringExtra("year");

        // Basic info display
        titleText.setText(title);
        yearText.setText(year);

        Glide.with(this)
                .load(posterUrl)
                .placeholder(R.drawable.placeholder)
                .into(posterImage);

        fetchMovieDetails(movieId);
        fetchTrailer(movieId);
    }

    private void fetchMovieDetails(int movieId) {
        TmdbClient.getInstance().getApi().getMovieDetails(movieId, API_KEY).enqueue(new Callback<Movie>() {
            @Override
            public void onResponse(Call<Movie> call, Response<Movie> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Movie movie = response.body();
                    overviewText.setText(movie.getOverview());
                    ratingText.setText(String.valueOf(movie.getRating()));
                }
            }

            @Override
            public void onFailure(Call<Movie> call, Throwable t) {
                overviewText.setText("Failed to load movie details.");
            }
        });
    }

    private void fetchTrailer(int movieId) {
        TmdbClient.getInstance().getApi().getMovieVideos(movieId, API_KEY).enqueue(new Callback<VideoResponse>() {
            @Override
            public void onResponse(Call<VideoResponse> call, Response<VideoResponse> response) {
                if (response.isSuccessful() && response.body() != null &&
                        response.body().getResults() != null &&
                        !response.body().getResults().isEmpty()) {

                    String youtubeKey = response.body().getResults().get(0).getKey();
                    loadTrailer(youtubeKey);
                } else {
                    loadTrailer(null);
                }
            }

            @Override
            public void onFailure(Call<VideoResponse> call, Throwable t) {
                loadTrailer(null);
            }
        });
    }

    private void loadTrailer(String youtubeKey) {
        WebSettings webSettings = trailerWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        trailerWebView.setWebViewClient(new WebViewClient());

        if (youtubeKey != null) {
            String videoUrl = "https://www.youtube.com/embed/" + youtubeKey + "?autoplay=1&vq=hd720";
            trailerWebView.loadUrl(videoUrl);
        } else {
            trailerWebView.loadData(
                    "<html><body style='color:white; background-color:black; text-align:center;'>" +
                            "<h3>No trailer available</h3></body></html>", "text/html", "UTF-8"
            );
        }
    }
}
