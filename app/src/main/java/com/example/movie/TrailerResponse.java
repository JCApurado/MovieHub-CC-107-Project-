package com.example.movie;

import java.util.List;

public class TrailerResponse {
    public List<Trailer> results;

    public static class Trailer {
        public String key;
        public String site;
        public String type;
    }
}
