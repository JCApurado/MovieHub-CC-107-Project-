package com.example.movie;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.ViewHolder> {

    private final Context context;
    private final List<Movie> movieList;

    public interface OnMovieClickListener {
        void onMovieClick(Movie movie);
    }

    private final OnMovieClickListener listener;

    public MovieAdapter(Context context, List<Movie> movieList, OnMovieClickListener listener) {
        this.context = context;
        this.movieList = movieList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MovieAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.poster_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Movie movie = movieList.get(position);

        // Load poster image with Glide
        Glide.with(context)
                .load(movie.getPoster())
                .placeholder(R.drawable.placeholder)
                .into(holder.imageView);

        // If your poster_item layout has a title text, enable below:
        // holder.textTitle.setText(movie.getNameOrTitle());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, MediaOverview.class);
            intent.putExtra("movie_id", movie.getId());
            intent.putExtra("poster_path", movie.getPoster());
            intent.putExtra("title", movie.getTitle());
            intent.putExtra("year", movie.getReleaseDate());
            if (listener != null) {
                listener.onMovieClick(movieList.get(position));
            }
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        // TextView textTitle; // Uncomment if you show title

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.posterImage);
            // textTitle = itemView.findViewById(R.id.posterTitle);
        }
    }
}
