package com.example.movie;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public class BottomnavigationActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_bottomnavigation);

        BottomNavigationView navigationView = findViewById(R.id.bottom_navigation);

        navigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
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
            }
        });

        if (getIntent().getBooleanExtra("load_home_fragment", false)) {
            if (savedInstanceState == null) {
                navigationView.setSelectedItemId(R.id.home);
            }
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
}
