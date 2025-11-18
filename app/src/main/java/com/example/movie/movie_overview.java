package com.example.movie;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class movie_overview extends AppCompatActivity {

    ImageView posterImage;
    TextView titleText, overviewText, releaseDateText, ratingText;

    TmdbApi api;

    RecyclerView actorList;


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
        actorList = findViewById(R.id.actor_list);




        String posterPath = getIntent().getStringExtra("poster_path");

        int movieId = getIntent().getIntExtra("movie_id", -1);

        int tvId = getIntent().getIntExtra("tv_id", -1);

        if (movieId != -1) {
            fetchMovieDetails(movieId);
            fetchMovieCredits(tvId);
        }

        if (tvId != -1) {
            fetchTVDetails(tvId);
            fetchTVCredits(tvId);
        }


        String imageUrl = "https://image.tmdb.org/t/p/w500" + posterPath;


        Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.placeholder) // Optional error placeholder
                .into(posterImage);


        actorList.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        );
    }
    private void fetchMovieDetails(int movieId) {
        api = RetrofitClient.getClient().create(TmdbApi.class);


        Call<Movie> call = api.getMovieDetails(movieId, Constants.TMDB_API_KEY);
        call.enqueue(new Callback<Movie>() {
            @Override
            public void onResponse(Call<Movie> call, Response<Movie> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Movie movie = response.body();

                    titleText.setText(movie.getNameOrTitle());
                    overviewText.setText(movie.getOverview());
                    releaseDateText.setText("Release: " + movie.getReleaseDate());
                    ratingText.setText(movie.getRating() + "/10");

                    String imageUrl = "https://image.tmdb.org/t/p/w500" + movie.getPoster();
                    Glide.with(movie_overview.this)
                            .load(imageUrl)
                            .into(posterImage);

                }
            }

            @Override
            public void onFailure(Call<Movie> call, Throwable t) {
                overviewText.setText("Failed to load movie details.");
            }
        });
    }
    private void fetchTVDetails(int tvId) {
        api = RetrofitClient.getClient().create(TmdbApi.class);

        Call<Movie> call = api.getTvDetails(tvId, Constants.TMDB_API_KEY);
        call.enqueue(new Callback<Movie>() {
            @Override
            public void onResponse(Call<Movie> call, Response<Movie> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Movie movie = response.body();

                    titleText.setText(movie.getNameOrTitle());
                    overviewText.setText(movie.getOverview());
                    releaseDateText.setText("Release: " + movie.getReleaseDate());
                    ratingText.setText(movie.getRating() + "/10");

                    String imageUrl = "https://image.tmdb.org/t/p/w500" + movie.getPoster();
                    Glide.with(movie_overview.this)
                            .load(imageUrl)
                            .into(posterImage);


                }
            }

            @Override
            public void onFailure(Call<Movie> call, Throwable t) {
                overviewText.setText("Failed to load movie details.");
            }
        });
        ImageView backArrow = findViewById(R.id.back_arrow);
        backArrow.setOnClickListener(v -> finish());
    }

    private void fetchMovieCredits(int movieId) {
        Call<Cast> call = api.getMovieCredits(movieId, Constants.TMDB_API_KEY);
        call.enqueue(new Callback<Cast>() {
            @Override
            public void onResponse(Call<Cast> call, Response<Cast> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ActorAdapter adapter = new ActorAdapter(
                            movie_overview.this,
                            response.body().getCast()
                    );
                    actorList.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<Cast> call, Throwable t) { }
        });
    }

    private void fetchTVCredits(int tvId) {
        Call<Cast> call = api.getTvCredits(tvId, Constants.TMDB_API_KEY);
        call.enqueue(new Callback<Cast>() {
            @Override
            public void onResponse(Call<Cast> call, Response<Cast> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ActorAdapter adapter = new ActorAdapter(
                            movie_overview.this,
                            response.body().getCast()
                    );
                    actorList.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<Cast> call, Throwable t) { }
        });
    }

}

