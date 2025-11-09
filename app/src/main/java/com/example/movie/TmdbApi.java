package com.example.movie;

import java.util.Map;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;
import retrofit2.http.QueryMap;

public interface TmdbApi {
    @GET("discover/movie")
    Call<Movie> getDiscoverMovies(@QueryMap Map<String, String> options);

    @GET("trending/tv/day")
    Call<Movie> getTrendingShows(@Query("api_key") String apiKey, @Query("include_adult") boolean includeAdult);

    @GET("movie/{movie_id}")
    Call<Movie> getMovieDetails(@Path("movie_id") int movieId, @Query("api_key") String apiKey);

    @GET("tv/{tv_id}")
    Call<Movie> getTvDetails(@Path("tv_id") int tvId, @Query("api_key") String apiKey);

}
