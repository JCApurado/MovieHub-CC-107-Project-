package com.example.movie;

import java.util.List;

public class MovieResponse {
    public List<Movie> results;
    private String title;
    private String overview;
    private String poster_path;
    private String release_date;
    private float vote_average;

    public String getTitle() { return title; }
    public String getOverview() { return overview; }
    public String getPosterPath() { return poster_path; }
    public String getReleaseDate() { return release_date; }
    public float getVoteAverage() { return vote_average; }
}
