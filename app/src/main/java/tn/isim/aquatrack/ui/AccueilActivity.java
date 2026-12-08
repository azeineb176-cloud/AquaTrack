package tn.isim.aquatrack.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.aquatrack.databinding.ActivityMainBinding;

public class AccueilActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Navigation vers l'historique
        binding.btnHistorique.setOnClickListener(v -> {

            Intent intent = new Intent(
                    AccueilActivity.this,
                    HistoriqueActivity.class
            );

            startActivity(intent);
        });

        // Navigation vers les paramètres
        binding.btnParametres.setOnClickListener(v -> {

            Intent intent = new Intent(
                    AccueilActivity.this,
                    ParametresActivity.class
            );

            startActivity(intent);
        });
    }
}