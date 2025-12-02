package com.example.movie;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.SearchView;
import android.widget.TextView;

import java.util.ArrayList;

public class SavedFragment extends Fragment {

    RecyclerView recyclerWillWatchMovies, recyclerWillWatchShows;
    SearchView searchView;

    private DatabaseHelper db;
    private String username;
    private boolean includeAdult = false;
    private static final String TAG = "SavedFragment";

    TextView labelMovies, labelShows, emptyText;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_saved, container, false);

        recyclerWillWatchMovies = view.findViewById(R.id.willwatch_movie);
        recyclerWillWatchShows = view.findViewById(R.id.willwatch_show);
        searchView = view.findViewById(R.id.search_view_saved);

        labelMovies = view.findViewById(R.id.label_movies);
        labelShows = view.findViewById(R.id.label_shows);
        emptyText = view.findViewById(R.id.empty_text);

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

        SharedPreferences sharedPreferences = requireActivity().getSharedPreferences("user_prefs", Context.MODE_PRIVATE);
        username = sharedPreferences.getString("username", "guest");

        boolean isGuest = username.equals("guest");

        if (isGuest) {
            // Optional: show message or hide RecyclerViews
            recyclerWillWatchMovies.setVisibility(View.GONE);
            recyclerWillWatchShows.setVisibility(View.GONE);
            Log.d(TAG, "Guest user — no saved items to show");
        } else {
            // Make sure RecyclerViews are visible
            recyclerWillWatchMovies.setVisibility(View.VISIBLE);
            recyclerWillWatchShows.setVisibility(View.VISIBLE);
        }


        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadAdultContentSetting();
        loadWillWatchMovies();
        loadWillWatchShows();
        updateVisibility();
    }

    private void loadAdultContentSetting() {
        if (!username.equals("guest")) {
            try (Cursor cursor = db.getUserData(username)) {
                if (cursor.moveToFirst()) {
                    int adultIndex = cursor.getColumnIndex(DatabaseHelper.COL_ADULT_CONTENT);
                    includeAdult = adultIndex != -1 && cursor.getInt(adultIndex) == 1;
                    Log.d(TAG, "Adult content preference loaded: " + includeAdult);
                }
            }
        } else {
            includeAdult = false;
            Log.d(TAG, "Guest user — adult content disabled");
        }
    }


    private void setupRecycler(RecyclerView recyclerView) {
        recyclerView.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );
    }

    private final ArrayList<Movie> movieList = new ArrayList<>();
    private void loadWillWatchMovies() {
        movieList.clear();

        Cursor cursor = db.getWillWatchItems(username);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
                if (!type.equals("movie")) continue;

                int movieId = cursor.getInt(cursor.getColumnIndexOrThrow("movie_id"));

                // Skip adult movies if user disallows adult content
                if (!includeAdult && db.isAdultMovie(movieId)) continue;

                Movie movie = new Movie();
                movie.id = movieId;
                movie.title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                movie.poster_path = cursor.getString(cursor.getColumnIndexOrThrow("poster_path"));

                movieList.add(movie);

            } while (cursor.moveToNext());

            cursor.close();
        }

        recyclerWillWatchMovies.setAdapter(
                new MovieAdapter(getContext(), movieList, movie -> saveToRecentlyViewed(
                        String.valueOf(movie.id),
                        movie.title,
                        movie.poster_path,
                        "movie",
                        movie.isAdult()
                ))
        );

    }

    private final ArrayList<TvShow> showList = new ArrayList<>();
    private void loadWillWatchShows() {
        showList.clear();

        Cursor cursor = db.getWillWatchItems(username);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                String type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
                if (!type.equals("tv")) continue;

                int tvId = cursor.getInt(cursor.getColumnIndexOrThrow("tv_id"));

                // Skip adult shows if user disallows adult content
                if (!includeAdult && db.isAdultTv(tvId)) continue;

                TvShow tvShow = new TvShow();
                tvShow.id = tvId;
                tvShow.name = cursor.getString(cursor.getColumnIndexOrThrow("title"));
                tvShow.poster_path = cursor.getString(cursor.getColumnIndexOrThrow("poster_path"));

                showList.add(tvShow);

            } while (cursor.moveToNext());

            cursor.close();
        }

        recyclerWillWatchShows.setAdapter(
                new TvShowAdapter(getContext(), showList, show -> saveToRecentlyViewed(
                        String.valueOf(show.id),
                        show.name,
                        show.poster_path,
                        "tv",
                        show.isAdult()
                ))
        );

    }

    private void updateVisibility() {

        boolean hasMovies = !movieList.isEmpty();
        boolean hasShows = !showList.isEmpty();

        labelMovies.setVisibility(hasMovies ? View.VISIBLE : View.GONE);
        recyclerWillWatchMovies.setVisibility(hasMovies ? View.VISIBLE : View.GONE);

        labelShows.setVisibility(hasShows ? View.VISIBLE : View.GONE);
        recyclerWillWatchShows.setVisibility(hasShows ? View.VISIBLE : View.GONE);

        if (!hasMovies && !hasShows) {
            emptyText.setVisibility(View.VISIBLE);
        } else {
            emptyText.setVisibility(View.GONE);
        }
    }

    private void saveToRecentlyViewed(String id, String title, String poster, String type, boolean isAdult) {
        SharedPreferences prefs = requireContext()
                .getSharedPreferences(getRecentPrefsName(), Context.MODE_PRIVATE);

        long timestamp = System.currentTimeMillis(); // used ONLY for sorting

        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(id, title + "|" + poster + "|" + timestamp + "|" + type + "|" + isAdult);
        editor.apply();
    }


    private String getRecentPrefsName() {
        if (username != null && !username.isEmpty()) {
            return "recent_views_" + username;  // ✅ per-account
        } else {
            return "recent_views_guest";        // ✅ guest history
        }
    }
}
