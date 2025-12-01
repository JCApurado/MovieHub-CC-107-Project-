package com.example.movie;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Movie {

    // ================= LIST RESPONSE =================
    @SerializedName("results")
    public List<Movie> results;

    // ================= BASIC FIELDS =================
    @SerializedName("poster_path")
    public String poster_path;

    @SerializedName("title")
    public String title;

    @SerializedName("release_date")
    public String release_date;

    @SerializedName("id")
    public int id;

    @SerializedName("overview")
    public String overview;

    @SerializedName("vote_average")
    public double vote_average;

    @SerializedName("adult")
    public boolean adult;

    // ================= ✅ GENRES (DETAILS API) =================
    @SerializedName("genres")
    private List<Genre> genres;

    // ================= OPTIONAL =================
    public long tempTimestamp;

    public Movie() {}

    public Movie(List<Movie> results, String poster_path, String title,
                 String release_date, int id, String overview,
                 double vote_average, boolean adult) {

        this.results = results;
        this.poster_path = poster_path;
        this.title = title;
        this.release_date = release_date;
        this.id = id;
        this.overview = overview;
        this.vote_average = vote_average;
        this.adult = adult;
    }

    // ================= SETTERS =================
    public void setPosterPath(String poster_path) {
        this.poster_path = poster_path;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setRelease_date(String release_date) {
        this.release_date = release_date;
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

    // ================= GETTERS =================
    public String getPoster() {
        return Constants.IMAGE_BASE_URL + poster_path;
    }

    public String getTitle() {
        return title;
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

    public float getRating() {
        return (float) vote_average;
    }

    public boolean isAdult() {
        return adult;
    }

    // ✅ ✅ GENRE GETTER
    public List<Genre> getGenres() {
        return genres;
    }
}
