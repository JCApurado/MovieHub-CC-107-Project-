package com.example.movie;

import android.os.Bundle;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

public class movie_overview extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_movie_overview);

        ImageView posterImage = findViewById(R.id.poster_image);


        String posterPath = getIntent().getStringExtra("poster_path");


        String imageUrl = "https://image.tmdb.org/t/p/w500" + posterPath;


        Glide.with(this)
                .load(imageUrl)
                .placeholder(R.drawable.placeholder) // Optional error placeholder
                .into(posterImage);
    }
}
