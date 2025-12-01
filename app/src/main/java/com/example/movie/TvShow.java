package com.example.movie;

import java.util.List;

public class TvShow {

    public List<TvShow> results;
    public String poster_path;
    public String name;
    public String first_air_date;
    public int id;
    public String overview;
    public double vote_average;
    public boolean adult;

    private List<Genre> genres;

    public TvShow() {

    }

    public String getPoster() {
        return Constants.IMAGE_BASE_URL + poster_path;
    }


    public void setPosterPath(String poster_path) {
        this.poster_path = poster_path;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setFirst_air_date(String first_air_date) {
        this.first_air_date = first_air_date;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setOverview(String overview) {
        this.overview = overview;
    }

    public void setVote_average(double vote_average) {
        this.vote_average = vote_average;
    }

    public void setAdult(boolean adult) {
        this.adult = adult;
    }

    public TvShow(List<TvShow> results, String poster_path, String name, String first_air_date, int id, String overview, double vote_average, boolean adult) {
        this.results = results;
        this.poster_path = poster_path;
        this.name = name;
        this.first_air_date = first_air_date;
        this.id = id;
        this.overview = overview;
        this.vote_average = vote_average;
        this.adult = adult;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }

    public String getOverview() {
        return overview;
    }

    public String getReleaseDate() {
        return first_air_date;
    }

    public float getRating() {
        return (float) vote_average;
    }

    public boolean isAdult() {
        return adult;
    }

    public List<Genre> getGenres() {
        return genres;
    }

}