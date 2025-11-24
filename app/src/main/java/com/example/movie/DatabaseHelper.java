package com.example.movie;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "MovieApp.db";
    public static final int DATABASE_VERSION = 5; // Increased version

    // Users table
    public static final String TABLE_USERS = "users";
    public static final String COL_ID = "ID";
    public static final String COL_USERNAME = "USERNAME";
    public static final String COL_PASSWORD = "PASSWORD";
    public static final String COL_NAME = "NAME";
    public static final String COL_BIRTHDAY = "BIRTHDAY";
    public static final String COL_EMAIL = "EMAIL";
    public static final String COL_PHONE = "PHONE";
    public static final String COL_ADULT_CONTENT = "ADULT_CONTENT";

    // Will Watch table
    public static final String TABLE_WILL_WATCH = "will_watch";
    public static final String COL_MOVIE_ID = "movie_id";
    public static final String COL_TV_ID = "tv_id";
    public static final String COL_TITLE = "title";
    public static final String COL_POSTER_PATH = "poster_path";
    public static final String COL_TYPE = "type"; // "movie" or "tv"
    public static final String COL_USER = "username"; // To support multiple users later
    public static final String COL_ADULT = "adult"; // NEW COLUMN

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Create users table
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "USERNAME TEXT UNIQUE, PASSWORD TEXT, NAME TEXT, BIRTHDAY TEXT, EMAIL TEXT, PHONE TEXT, ADULT_CONTENT INTEGER DEFAULT 0)");

        // Create will_watch table with adult column
        db.execSQL("CREATE TABLE " + TABLE_WILL_WATCH + " (" +
                "ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "movie_id INTEGER, " +
                "tv_id INTEGER, " +
                "title TEXT, " +
                "poster_path TEXT, " +
                "type TEXT, " +
                "username TEXT," +
                "adult INTEGER DEFAULT 0)"); // 0 = false, 1 = true
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WILL_WATCH);
        onCreate(db);
    }

    // === Save to Will Watch ===
    public boolean addToWillWatch(String username, int movieId, int tvId, String title, String posterPath, String type, boolean isAdult) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MOVIE_ID, movieId > 0 ? movieId : null);
        values.put(COL_TV_ID, tvId > 0 ? tvId : null);
        values.put(COL_TITLE, title);
        values.put(COL_POSTER_PATH, posterPath);
        values.put(COL_TYPE, type);
        values.put(COL_USER, username);
        values.put(COL_ADULT, isAdult ? 1 : 0);

        long result = db.insert(TABLE_WILL_WATCH, null, values);
        return result != -1;
    }

    public boolean isAdultMovie(int movieId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT adult FROM " + TABLE_WILL_WATCH + " WHERE movie_id = ?", new String[]{String.valueOf(movieId)});
        boolean isAdult = false;
        if (cursor.moveToFirst()) {
            isAdult = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ADULT)) == 1;
        }
        cursor.close();
        return isAdult;
    }

    // Check if a saved TV show is adult
    public boolean isAdultTv(int tvId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT adult FROM " + TABLE_WILL_WATCH + " WHERE tv_id = ?", new String[]{String.valueOf(tvId)});
        boolean isAdult = false;
        if (cursor.moveToFirst()) {
            isAdult = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ADULT)) == 1;
        }
        cursor.close();
        return isAdult;
    }

    // Check if already saved
    public boolean isAlreadySaved(String username, int movieId, int tvId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT 1 FROM " + TABLE_WILL_WATCH +
                " WHERE username = ? AND " +
                "(movie_id = ? OR tv_id = ?)";
        Cursor cursor = db.rawQuery(query, new String[]{username, String.valueOf(movieId), String.valueOf(tvId)});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    // Get all will watch items for a user
    public Cursor getWillWatchItems(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_WILL_WATCH +
                " WHERE username = ? ORDER BY ID DESC", new String[]{username});
    }

    // Remove from will watch
    public boolean removeFromWillWatch(String username, int movieId, int tvId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_WILL_WATCH,
                "username = ? AND (movie_id = ? OR tv_id = ?)",
                new String[]{username, String.valueOf(movieId), String.valueOf(tvId)}) > 0;
    }

    // Old methods (keep them if needed)
    public Cursor getUserData(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE USERNAME = ?", new String[]{username});
    }

    public void updateUser(String username, ContentValues contentValues) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.update(TABLE_USERS, contentValues, "USERNAME = ?", new String[]{username});
    }

    public void deleteUser(String username) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_USERS, "USERNAME = ?", new String[]{username});
    }
}