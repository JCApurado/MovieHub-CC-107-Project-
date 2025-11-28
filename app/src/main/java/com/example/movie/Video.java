// Video.java
package com.example.movie;

import java.util.List;

public class Video {
    private int id;
    private List<VideoResult> results;

    public int getId() { return id; }
    public List<VideoResult> getResults() { return results; }

    // Inner class for actual video items
    public static class VideoResult {
        private String key;
        private String name;
        private String site;
        private String type;

        public String getKey() { return key; }
        public String getName() { return name; }
        public String getSite() { return site; }
        public String getType() { return type; }
    }
}