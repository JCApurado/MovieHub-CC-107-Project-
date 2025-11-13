package com.example.movie;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TmdbApi {

    // Trending
    @GET("trending/movie/day")
    Call<MovieResponse> getTrendingMovies(@Query("api_key") String apiKey);

    @GET("trending/tv/day")
    Call<MovieResponse> getTrendingShows(@Query("api_key") String apiKey);

    // Movie / TV details
    @GET("movie/{movie_id}")
    Call<Movie> getMovieDetails(@Path("movie_id") int movieId, @Query("api_key") String apiKey);

    @GET("tv/{tv_id}")
    Call<Movie> getTvDetails(@Path("tv_id") int tvId, @Query("api_key") String apiKey);

    // Videos (trailers)
    @GET("movie/{movie_id}/videos")
    Call<VideoResponse> getMovieVideos(@Path("movie_id") int movieId, @Query("api_key") String apiKey);

    // --- NEW: Upcoming movies and on-the-air TV (used by HomeFragment)
    @GET("movie/upcoming")
    Call<MovieResponse> getUpcomingMovies(@Query("api_key") String apiKey);

    @GET("tv/on_the_air")
    Call<MovieResponse> getOnTheAirShows(@Query("api_key") String apiKey);
}
