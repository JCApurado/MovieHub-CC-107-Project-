package com.example.movie;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class movie_overview extends AppCompatActivity {

    ImageView posterImage;
    TextView titleText, overviewText, releaseDateText, ratingText;

    TmdbApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_movie_overview);

        posterImage = findViewById(R.id.poster_image);
        titleText = findViewById(R.id.title);
        overviewText = findViewById(R.id.overview);
        releaseDateText = findViewById(R.id.release_date);
        ratingText = findViewById(R.id.rating_text);



        String posterPath = getIntent().getStringExtra("poster_path");

        int movieId = getIntent().getIntExtra("movie_id", -1);

        if (movieId != -1) {
            fetchMovieDetails(movieId);
        }


        String imageUrl = "https://image.tmdb.org/t/p/w500" + posterPath;


        Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.placeholder) // Optional error placeholder
                .into(posterImage);
    }
    private void fetchMovieDetails(int movieId) {
        api = RetrofitClient.getClient().create(TmdbApi.class);

        Call<MovieResponse> call = api.getMovieDetails(movieId, Constants.TMDB_API_KEY);
        call.enqueue(new Callback<MovieResponse>() {
            @Override
            public void onResponse(Call<MovieResponse> call, Response<MovieResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    MovieResponse movie = response.body();

                    titleText.setText(movie.getTitle());
                    overviewText.setText(movie.getOverview());
                    releaseDateText.setText("Release: " + movie.getReleaseDate());
                    ratingText.setText(movie.getVoteAverage() + "/10");

                    String imageUrl = "https://image.tmdb.org/t/p/w500" + movie.getPosterPath();
                    Glide.with(movie_overview.this)
                            .load(imageUrl)
                            .into(posterImage);
                }
            }

            @Override
            public void onFailure(Call<MovieResponse> call, Throwable t) {
                overviewText.setText("Failed to load movie details.");
            }
        });
    }
}

