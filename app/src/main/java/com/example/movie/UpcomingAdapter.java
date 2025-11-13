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

public class UpcomingAdapter extends RecyclerView.Adapter<UpcomingAdapter.ViewHolder> {

    private final Context context;
    private List<Movie> upcomingList;

    public UpcomingAdapter(Context context, List<Movie> upcomingList) {
        this.context = context;
        this.upcomingList = upcomingList;
    }

    // helper to update dataset
    public void updateList(List<Movie> newList) {
        this.upcomingList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UpcomingAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Use the item layout (item_upcoming.xml). Make sure that file exists in res/layout.
        View view = LayoutInflater.from(context).inflate(R.layout.item_upcoming, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UpcomingAdapter.ViewHolder holder, int position) {
        Movie movie = upcomingList.get(position);

        Glide.with(context)
                .load(movie.getPoster())
                .placeholder(R.drawable.placeholder)
                .into(holder.imageView);

        holder.itemView.setOnClickListener(v -> {
            // Open your movie overview activity (movie_overview)
            Intent intent = new Intent(context, movie_overview.class);
            intent.putExtra("movie_id", movie.getId());
            intent.putExtra("poster_path", movie.getPoster());
            intent.putExtra("title", movie.getNameOrTitle());
            intent.putExtra("year", movie.getReleaseDate());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return upcomingList == null ? 0 : upcomingList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // item_upcoming must have ImageView id imageUpcoming (see example XML below)
            imageView = itemView.findViewById(R.id.imageUpcoming);
        }
    }
}
