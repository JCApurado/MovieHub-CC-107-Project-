package com.example.movie;

import java.util.Map;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

public interface TmdbApi {

    @GET("trending/movie/day")
    Call<Movie> getTrendingMovies(@QueryMap Map<String, String> options);

    @GET("trending/tv/day")
    Call<Movie> getTrendingShows(@QueryMap Map<String, String> options);

    @GET("movie/{movie_id}")
    Call<Movie> getMovieDetails(@Path("movie_id") int movieId, @Query("api_key") String apiKey);

    @GET("tv/{tv_id}")
    Call<Movie> getTvDetails(@Path("tv_id") int tvId, @Query("api_key") String apiKey);

    @GET("discover/movie")
    Call<MovieResponse> getMoviesByGenre(@Query("api_key") String apiKey, @Query("with_genres") int genreId);

    @GET("discover/tv")
    Call<MovieResponse> getShowsByGenre(@Query("api_key") String apiKey, @Query("with_genres") int genreId);

    @GET("search/movie")
    Call<MovieResponse> searchMovies(@Query("api_key") String apiKey, @Query("query") String query, @Query("include_adult") boolean includeAdult);

    @GET("search/tv")
    Call<MovieResponse> searchShows(@Query("api_key") String apiKey, @Query("query") String query, @Query("include_adult") boolean includeAdult);
}
