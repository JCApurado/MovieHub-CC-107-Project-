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
    Call<Movie> getTrendingShows(@QueryMap Map<String, String> options);

    @GET("movie/{movie_id}")
    Call<Movie> getMovieDetails(@Path("movie_id") int movieId, @Query("api_key") String apiKey);

    @GET("tv/{tv_id}")
    Call<Movie> getTvDetails(@Path("tv_id") int tvId, @Query("api_key") String apiKey);

    @GET("discover/movie")
    Call<Movie> getMoviesByGenre(@Query("api_key") String apiKey, @Query("with_genres") int genreId);

    @GET("discover/tv")
    Call<Movie> getShowsByGenre(@Query("api_key") String apiKey, @Query("with_genres") int genreId);

    @GET("search/movie")
    Call<Movie> searchMovies(@QueryMap Map<String, String> options, @Query("query") String query);

    @GET("search/tv")
    Call<Movie> searchShows(@QueryMap Map<String, String> options, @Query("query") String query);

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


}
