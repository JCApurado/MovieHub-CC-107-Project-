package com.example.movie;

import java.util.Map;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

public interface TmdbApi {

    @GET("discover/movie")
    Call<Movie> getTrendingMovies(@QueryMap Map<String, String> options);

    @GET("discover/tv")
    Call<TvShow> getTrendingShows(@QueryMap Map<String, String> options);

    @GET("movie/{movie_id}")
    Call<Movie> getMovieDetails(@Path("movie_id") int movieId, @Query("api_key") String apiKey);

    @GET("tv/{tv_id}")
    Call<TvShow> getTvDetails(@Path("tv_id") int tvId, @Query("api_key") String apiKey);

    @GET("discover/movie")
    Call<Movie> getMoviesByGenre(@Query("api_key") String apiKey, @Query("with_genres") int genreId);

    @GET("discover/tv")
    Call<TvShow> getShowsByGenre(@Query("api_key") String apiKey, @Query("with_genres") int genreId);

    @GET("search/movie")
    Call<Movie> searchMovies(@QueryMap Map<String, String> options, @Query("query") String query);

    @GET("search/tv")
    Call<TvShow> searchShows(@QueryMap Map<String, String> options, @Query("query") String query);

    @GET("movie/{movie_id}/credits")
    Call<Cast> getMovieCredits(
            @Path("movie_id") int movieId,
            @Query("api_key") String apiKey
    );

    @GET("tv/{tv_id}/credits")
    Call<Cast> getTvCredits(
            @Path("tv_id") int tvId,
            @Query("api_key") String apiKey
    );

    @GET("movie/{movie_id}/videos")
    Call<Video> getMovieVideos(
            @Path("movie_id") int movieId,
            @Query("api_key") String apiKey
    );

    @GET("tv/{tv_id}/videos")
    Call<Video> getTvVideos(
            @Path("tv_id") int tvId,
            @Query("api_key") String apiKey
    );

    @GET("movie/{movie_id}/reviews")
    Call<Review> getMovieReviews(
            @Path("movie_id") int movieId,
            @Query("api_key") String apiKey
    );

    @GET("tv/{tv_id}/reviews")
    Call<Review> getTvReviews(
            @Path("tv_id") int tvId,
            @Query("api_key") String apiKey
    );

    @GET("movie/upcoming")
    Call<Movie> getUpcomingMovies(@Query("api_key") String apiKey);

    @GET("tv/on_the_air")
    Call<TvShow> getUpcomingShows(@Query("api_key") String apiKey);



}
