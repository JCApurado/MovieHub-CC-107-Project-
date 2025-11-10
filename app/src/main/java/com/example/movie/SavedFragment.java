package com.example.movie;

import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;

import com.example.movie.MovieAdapter;
import com.example.movie.Movie;
import com.example.movie.R;

import java.util.ArrayList;

public class SavedFragment extends Fragment {

    RecyclerView recyclerWillWatchMovies, recyclerWillWatchShows, recyclerBookmarkedMovies, recyclerBookmarkedShows;
    SearchView searchView;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_saved, container, false);

        recyclerWillWatchMovies = view.findViewById(R.id.willwatch_movie);
        recyclerWillWatchShows = view.findViewById(R.id.willwatch_show);
        recyclerBookmarkedMovies = view.findViewById(R.id.bookmarked_movie);
        recyclerBookmarkedShows = view.findViewById(R.id.bookmarked_show);
        searchView = view.findViewById(R.id.search_view_saved);

        setupRecycler(recyclerWillWatchMovies);
        setupRecycler(recyclerWillWatchShows);
        setupRecycler(recyclerBookmarkedMovies);
        setupRecycler(recyclerBookmarkedShows);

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

        return view;
    }

    private void setupRecycler(RecyclerView recyclerView) {
        recyclerView.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );

        /*ArrayList<Movie> list = new ArrayList<>();
        list.add(new Movie( "https://posterhouse.org/wp-content/uploads/2021/05/moonlight_0.jpg"));
        list.add(new Movie( "https://i.ebayimg.com/images/g/FKsAAOSw8DZgGo2i/s-l1200.jpg"));
        list.add(new Movie( "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcT9lade51n35Gg_5nTbCxjncMjj6e0cQ8ofAA&s"));
        list.add(new Movie( "https://www.washingtonpost.com/graphics/2019/entertainment/oscar-nominees-movie-poster-design/img/black-panther-web.jpg"));

        MovieAdapter adapter = new MovieAdapter(getContext(), list);
        recyclerView.setAdapter(adapter);*/
    }
}
