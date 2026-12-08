package tn.isim.aquatrack.ui;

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

        // Retour vers l'écran d'accueil
        binding.btnRetourAccueil.setOnClickListener(v -> finish());
    }
}