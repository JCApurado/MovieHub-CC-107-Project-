package com.example.movie;

import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkRequest;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class BottomNavigationActivity extends AppCompatActivity {

    private ConnectivityManager connectivityManager;
    private ConnectivityManager.NetworkCallback networkCallback;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        setupInstantInternetListener();

        setContentView(R.layout.activity_bottomnavigation);

        BottomNavigationView navigationView = findViewById(R.id.bottom_navigation);

        navigationView.setOnItemSelectedListener(item -> {
            Fragment fragment = null;

            int id = item.getItemId();
            if (id == R.id.home) {
                fragment = new HomeFragment();
            } else if (id == R.id.discover) {
                fragment = new DiscoverFragment();
            } else if (id == R.id.saved) {
                fragment = new SavedFragment();
            } else if (id == R.id.profile) {
                fragment = new ProfileFragment();
            }

            return loadFragment(fragment);
        });

        if (savedInstanceState == null) {
            navigationView.setSelectedItemId(R.id.home);
        }
    }


    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.frame_container, fragment)
                    .commit();
            return true;
        }
        return false;
    }

    private void setupInstantInternetListener() {

        connectivityManager =
                (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);

        NetworkRequest networkRequest = new NetworkRequest.Builder().build();

        networkCallback = new ConnectivityManager.NetworkCallback() {

            @Override
            public void onLost(@NonNull Network network) {
                runOnUiThread(() -> {
                    startActivity(new Intent(BottomNavigationActivity.this, NoInternetActivity.class));
                    finish(); // prevents back navigation
                });
            }

            @Override
            public void onAvailable(@NonNull Network network) {
                // Optional: You can handle reconnection here if needed
            }
        };

        connectivityManager.registerNetworkCallback(networkRequest, networkCallback);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (connectivityManager != null && networkCallback != null) {
            connectivityManager.unregisterNetworkCallback(networkCallback);
        }
    }



}
