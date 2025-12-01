package com.example.movie;

import java.util.List;

public class Review {
    private List<Review> results;

    public List<Review> getResults() {
        return results;
    }
    private String author;
    private String content;

    private AuthorDetails author_details;

    public String getAuthor() {
        return author;
    }

    public String getContent() {
        return content;
    }

    public AuthorDetails getAuthorDetails() {
        return author_details;
    }

    // ======================
    public static class AuthorDetails {
        private Float rating; // TMDB gives 0–10 or null

        public Float getRating() {
            return rating;
        }
    }
}

