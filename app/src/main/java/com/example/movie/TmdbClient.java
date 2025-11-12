package com.example.movie;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class TmdbClient {
    private static final String BASE_URL = "https://api.themoviedb.org/3/";
    private static TmdbClient instance;
    private final TmdbApi api;

    private TmdbClient() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        api = retrofit.create(TmdbApi.class);
    }

    public static synchronized TmdbClient getInstance() {
        if (instance == null) {
            instance = new TmdbClient();
        }
        return instance;
    }

    public TmdbApi getApi() {
        return api;
    }
}
