package com.example.movie;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import java.util.ArrayList;

public class SavedFragment extends Fragment {

    RecyclerView recyclerWillWatchMovies, recyclerWillWatchShows;
    SearchView searchView;

    DatabaseHelper db;
    String username;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_saved, container, false);

        recyclerWillWatchMovies = view.findViewById(R.id.willwatch_movie);
        recyclerWillWatchShows = view.findViewById(R.id.willwatch_show);
        searchView = view.findViewById(R.id.search_view_saved);

        setupRecycler(recyclerWillWatchMovies);
        setupRecycler(recyclerWillWatchShows);

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                Intent intent = new Intent(getContext(), SearchActivity.class);
                intent.putExtra("query", query);
                startActivity(intent);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                return false;
            }
        });

        db = new DatabaseHelper(getContext());

        SharedPreferences sharedPreferences = getActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        username = sharedPreferences.getString("username", null);

        // Initial load
        loadWillWatchMovies();
        loadWillWatchShows();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when returning to fragment
        loadWillWatchMovies();
        loadWillWatchShows();
    }

    private void setupRecycler(RecyclerView recyclerView) {
        recyclerView.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );
    }

    private void loadWillWatchMovies() {
        Cursor cursor = db.getWillWatchItems(username);

        ArrayList<Movie> movieList = new ArrayList<>();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
                if (!type.equals("movie")) continue;

                Movie movie = new Movie();
                movie.id = cursor.getInt(cursor.getColumnIndexOrThrow("movie_id"));
                movie.title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                movie.poster_path = cursor.getString(cursor.getColumnIndexOrThrow("poster_path"));

                movieList.add(movie);

            } while (cursor.moveToNext());

            cursor.close();
        }

        recyclerWillWatchMovies.setAdapter(new MovieAdapter(getContext(), movieList));
    }

    private void loadWillWatchShows() {
        Cursor cursor = db.getWillWatchItems(username);

        ArrayList<TvShow> showList = new ArrayList<>();

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
                if (!type.equals("tv")) continue;

                TvShow tvShow = new TvShow();
                tvShow.id = cursor.getInt(cursor.getColumnIndexOrThrow("tv_id"));
                tvShow.name = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                tvShow.poster_path = cursor.getString(cursor.getColumnIndexOrThrow("poster_path"));

                showList.add(tvShow);

            } while (cursor.moveToNext());

            cursor.close();
        }

        recyclerWillWatchShows.setAdapter(new TvShowAdapter(getContext(), showList));
    }
}
