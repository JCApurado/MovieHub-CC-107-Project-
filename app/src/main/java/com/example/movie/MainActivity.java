package com.example.movie;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.NetworkRequest;
import android.os.Bundle;
import android.os.Handler;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final long SPLASH_DELAY = 1500; // 1.5 seconds
    private ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);


        LinearLayout rootLayout = findViewById(R.id.logo);

        // Fade-in animation
        rootLayout.setAlpha(0f);
        rootLayout.animate().alpha(1f).setDuration(800).start();

        // Setup real-time internet listener
        setupInstantInternetListener();

        // Splash delay logic
        new Handler().postDelayed(() -> {
            if (!isInternetAvailable()) {
                startActivity(new Intent(MainActivity.this, NoInternetActivity.class));
                finish();
                return;
            }

            SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
            String username = prefs.getString("username", null);

            Intent intent;
            if (username != null && !username.equals("guest")) {
                // Logged in → go to BottomNavigation
                intent = new Intent(MainActivity.this, BottomNavigationActivity.class);
                intent.putExtra("load_home_fragment", true);
            } else {
                // Not logged in → go to Login
                intent = new Intent(MainActivity.this, Login.class);
            }

            startActivity(intent);
            finish();

        }, SPLASH_DELAY);
    }

    private void setupInstantInternetListener() {
        connectivityManager = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        if (connectivityManager == null) return;

        NetworkRequest networkRequest = new NetworkRequest.Builder().build();

        networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onLost(@NonNull Network network) {
                runOnUiThread(() -> {
                    startActivity(new Intent(MainActivity.this, NoInternetActivity.class));
                    finish();
                });
            }
        };

        connectivityManager.registerNetworkCallback(networkRequest, networkCallback);
    }

    private boolean isInternetAvailable() {
        if (connectivityManager == null) return false;

        NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(connectivityManager.getActiveNetwork());
        return capabilities != null &&
                (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                        capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (connectivityManager != null && networkCallback != null) {
            connectivityManager.unregisterNetworkCallback(networkCallback);
        }
    }
}
