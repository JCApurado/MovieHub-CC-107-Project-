package com.example.movie;

import java.util.List;

public class Cast {

    private List<Cast> cast;

    public List<Cast> getCast() {
        return cast;
    }
    private String name;
    private String profile_path; // actor image

    public String getName() {
        return name;
    }

    public String getProfilePath() {
        return profile_path;
    }
}
