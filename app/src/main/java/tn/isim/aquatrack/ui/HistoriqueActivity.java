package tn.isim.aquatrack.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.aquatrack.databinding.ActivityHistoriqueBinding;

public class HistoriqueActivity extends AppCompatActivity {

    private ActivityHistoriqueBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityHistoriqueBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Consulter la journée actuelle
        binding.btnVoirJournee.setOnClickListener(v -> {

            Intent intent = new Intent(
                    HistoriqueActivity.this,
                    DetailJourneeActivity.class
            );

            // Transmission de la date actuelle
            intent.putExtra(
                    DetailJourneeActivity.EXTRA_DATE,
                    System.currentTimeMillis()
            );

            startActivity(intent);
        });

        // Retour vers l'accueil
        binding.btnRetourAccueil.setOnClickListener(v -> finish());
    }
}