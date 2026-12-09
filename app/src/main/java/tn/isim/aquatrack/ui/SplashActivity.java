
package tn.isim.aquatrack.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.aquatrack.databinding.ActivitySplashBinding;
import tn.isim.aquatrack.util.PreferencesUtilisateur;

public class SplashActivity extends AppCompatActivity {

    private ActivitySplashBinding binding;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable ouvrirAccueil = () -> {
        Intent intent = new Intent(
                SplashActivity.this,
                AccueilActivity.class
        );
        startActivity(intent);
        finish();
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        new PreferencesUtilisateur(this).appliquerLangue();

        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        handler.postDelayed(ouvrirAccueil, 2000);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(ouvrirAccueil);
        super.onDestroy();
    }
}
