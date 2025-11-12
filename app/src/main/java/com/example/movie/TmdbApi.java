package com.example.movie;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TmdbApi {

    // Get trending movies of the day
    @GET("trending/movie/day")
    Call<MovieResponse> getTrendingMovies(@Query("api_key") String apiKey);

    // Get trending TV shows of the day
    @GET("trending/tv/day")
    Call<MovieResponse> getTrendingShows(@Query("api_key") String apiKey);

    // Get detailed info about a specific movie
    @GET("movie/{movie_id}")
    Call<Movie> getMovieDetails(@Path("movie_id") int movieId, @Query("api_key") String apiKey);

    // Get detailed info about a specific TV show
    @GET("tv/{tv_id}")
    Call<Movie> getTvDetails(@Path("tv_id") int tvId, @Query("api_key") String apiKey);

    // 🔹 NEW: Get movie videos (trailers)
    @GET("movie/{movie_id}/videos")
    Call<VideoResponse> getMovieVideos(@Path("movie_id") int movieId, @Query("api_key") String apiKey);
}
