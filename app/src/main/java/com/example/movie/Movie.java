package com.example.movie;

public class Movie {
    public String poster_path;
    public String name; // for TV shows
    public String title; // for movies

    public String getPoster() {
        return Constants.IMAGE_BASE_URL + poster_path;
    }

    public String getNameOrTitle() {
        return title != null ? title : name;
    }
}
