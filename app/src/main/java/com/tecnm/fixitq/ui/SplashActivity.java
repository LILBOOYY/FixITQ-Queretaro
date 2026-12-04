package com.tecnm.fixitq.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.tecnm.fixitq.databinding.ActivitySplashBinding;

public class SplashActivity extends AppCompatActivity {

    private static final long DURACION_SPLASH_MS = 2000L;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable navegarRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySplashBinding binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        navegarRunnable = () -> {
            if (isFinishing() || isDestroyed()) return;

            Class<?> destino = FirebaseAuth.getInstance().getCurrentUser() != null
                    ? MainActivity.class
                    : LoginActivity.class;

            Intent intent = new Intent(SplashActivity.this, destino);
            startActivity(intent);
            finish();
        };

        handler.postDelayed(navegarRunnable, DURACION_SPLASH_MS);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(navegarRunnable);
        super.onDestroy();
    }
}