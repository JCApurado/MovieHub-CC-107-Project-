package com.example.movie;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class ActorAdapter extends RecyclerView.Adapter<ActorAdapter.ActorViewHolder> {

    Context context;
    List<Cast> castList;

    public ActorAdapter(Context context, List<Cast> castList) {
        this.context = context;
        this.castList = castList;
    }

    @NonNull
    @Override
    public ActorViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.actor_item, parent, false);
        return new ActorViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ActorViewHolder holder, int position) {
        Cast actor = castList.get(position);

        holder.name.setText(actor.getName());

        String imgUrl = "https://image.tmdb.org/t/p/w200" + actor.getProfilePath();

        Glide.with(context)
                .load(imgUrl)
                .placeholder(R.drawable.placeholder)
                .into(holder.image);
    }

    @Override
    public int getItemCount() {
        return castList.size();
    }

    public static class ActorViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView name;

        public ActorViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.actor_image);
            name = itemView.findViewById(R.id.actor_name);
        }
    }
}
