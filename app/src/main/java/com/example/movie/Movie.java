package com.example.movie;

public class Movie {
    private String posterUrl;

    public Movie(String posterUrl) {
        this.posterUrl = posterUrl;
    }
    public String getPosterUrl() {
        return posterUrl;
    }

    public void setPosterUrl(String posterUrl) {
        this.posterUrl = posterUrl;
    }
}
