package com.example.movie;

public class Movie {
    public String poster_path;
    public String name; // for TV shows
    public String title; // for movies
    public int id;
    public String overview;
    public String release_date;

    public String rating;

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

    public String getRating(){
        return rating;
    }
}
