package com.example.movie;

import java.util.List;

public class Movie {


    public List<Movie> results;

    public String poster_path;
    public String name; // for TV shows
    public String title; // for movies
    public int id;
    public String overview;
    public String release_date;
    public boolean adult;

    public float vote_average;

    public String getPoster() {
        return Constants.IMAGE_BASE_URL + poster_path;
    }

    public String getNameOrTitle() {
        return title != null ? title : name;
    }

    public int getId() {
        return id;
    }

    public String getOverview() {
        return overview;
    }

    public String getReleaseDate() {
        return release_date;
    }

    public float getRating(){
        return vote_average;
    }

    public boolean isAdult() {
        return adult;
    }
}
