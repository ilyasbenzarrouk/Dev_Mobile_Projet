package com.example.restaurantmanager.BENZARROUK_ILYAS.activities;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import com.example.restaurantmanager.BENZARROUK_ILYAS.R;
import com.example.restaurantmanager.BENZARROUK_ILYAS.utils.SessionManager;
import com.example.restaurantmanager.BENZARROUK_ILYAS.network.FastApiClient;

public class SplashActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        FastApiClient.warmUp();

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Class<?> destination = new SessionManager(this).isLoggedIn() ? MainActivity.class : LoginActivity.class;
            startActivity(new Intent(this, destination));
            finish();
        }, 900);
    }
}
