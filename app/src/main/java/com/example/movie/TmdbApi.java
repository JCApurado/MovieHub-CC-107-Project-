package com.example.movie;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface TmdbApi {
    @GET("trending/movie/day")
    Call<Movie> getTrendingMovies(@Query("api_key") String apiKey);

    @GET("trending/tv/day")
    Call<Movie> getTrendingShows(@Query("api_key") String apiKey);

    @GET("movie/{movie_id}")
    Call<Movie> getMovieDetails(@Path("movie_id") int movieId, @Query("api_key") String apiKey);

    @GET("tv/{tv_id}")
    Call<Movie> getTvDetails(@Path("tv_id") int tvId, @Query("api_key") String apiKey);

}

