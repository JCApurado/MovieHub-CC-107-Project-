package com.example.movie;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY = 1500; // 1.5 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        LinearLayout rootLayout = findViewById(R.id.logo);

        // Fade-in animation
        rootLayout.setAlpha(0f);
        rootLayout.animate().alpha(1f).setDuration(800).start();

        new Handler().postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
            String username = prefs.getString("username", null);

            Intent intent;
            if (username != null && !username.equals("guest")) {
                // Logged in → go to BottomNavigation
                intent = new Intent(MainActivity.this, BottomnavigationActivity.class);
                intent.putExtra("load_home_fragment", true);
            } else {
                // Not logged in → go to Login
                intent = new Intent(MainActivity.this, Login.class);
            }

            startActivity(intent);
            finish();

        }, SPLASH_DELAY);
    }
}
