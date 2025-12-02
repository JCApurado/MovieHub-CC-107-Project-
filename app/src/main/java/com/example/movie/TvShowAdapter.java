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

public class TvShowAdapter extends RecyclerView.Adapter<TvShowAdapter.ViewHolder> {

    private final Context context;
    private final List<TvShow> tvShowList;

    public interface OnShowClickListener {
        void onShowClick(TvShow show);
    }

    private final OnShowClickListener listener;

    public TvShowAdapter(Context context, List<TvShow> tvShowList, OnShowClickListener listener) {
        this.context = context;
        this.tvShowList = tvShowList;
        this.listener = listener;
    }


    @NonNull
    @Override
    public TvShowAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.poster_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TvShow tv = tvShowList.get(position);

        // Load poster image with Glide
        Glide.with(context)
                .load(tv.getPoster())     // Full TMDB image URL
                .placeholder(R.drawable.placeholder)  // Optional placeholder
                .into(holder.imageView);



        // If your poster_item layout has a title text, enable below:
        // holder.textTitle.setText(movie.getNameOrTitle());

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, MediaOverview.class);
            intent.putExtra("tv_id", tv.getId());
            intent.putExtra("poster_path", tv.getPoster());
            intent.putExtra("title", tv.getName());
            intent.putExtra("year", tv.getReleaseDate());
            if (listener != null) {
                listener.onShowClick(tvShowList.get(position));
            }
            context.startActivity(intent);
        });

    }

    @Override
    public int getItemCount() {
        return tvShowList.size();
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
