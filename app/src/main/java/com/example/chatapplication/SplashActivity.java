package com.example.chatapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {
    private static final int SPLASH_DELAY_MS = 2000; // 2 seconds

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                // Check if any user is logged in using SQLite database
                UserLab userLab = UserLab.get(SplashActivity.this);
                boolean isLoggedIn = userLab.isAnyUserLoggedIn();

                // Double-check with SharedPreferences as backup
                SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
                boolean isLoggedInPrefs = prefs.getBoolean("isLoggedIn", false);

                Intent intent;
                if (isLoggedIn && isLoggedInPrefs) {
                    // User is logged in, go to MainActivity
                    intent = new Intent(SplashActivity.this, MainActivity.class);
                } else {
                    // User is not logged in, go to LoginActivity
                    // Also clean up any inconsistent state
                    userLab.logoutAllUsers();
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putBoolean("isLoggedIn", false);
                    editor.apply();

                    intent = new Intent(SplashActivity.this, LoginActivity.class);
                }
                startActivity(intent);
                finish(); // Close the splash activity
            }
        }, SPLASH_DELAY_MS);
    }
}