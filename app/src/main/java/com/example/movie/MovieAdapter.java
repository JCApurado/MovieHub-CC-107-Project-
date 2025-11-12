package com.example.movie;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.ViewHolder> {

    private Context context;
    private List<Movie> movieList;

    public MovieAdapter(Context context, List<Movie> movieList) {
        this.context = context;
        this.movieList = movieList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_movie, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Movie movie = movieList.get(position);

        // Load TMDB image with proper base URL
        Glide.with(context)
                .load("https://image.tmdb.org/t/p/w500" + movie.getPoster())
                .placeholder(R.drawable.placeholder)
                .into(holder.imageView);

        holder.textTitle.setText(movie.getNameOrTitle());
        holder.textRating.setText(String.valueOf(movie.getRating()));

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, movie_overview.class);
            intent.putExtra("movie_id", movie.getId());
            intent.putExtra("poster_path", "https://image.tmdb.org/t/p/w500" + movie.getPoster());
            intent.putExtra("title", movie.getNameOrTitle());
            intent.putExtra("year", movie.getReleaseDate());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView textTitle, textRating;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.posterImage);
            textTitle = itemView.findViewById(R.id.titleText);
            textRating = itemView.findViewById(R.id.ratingText);
        }
    }
}
