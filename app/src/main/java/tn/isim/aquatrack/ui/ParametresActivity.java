package tn.isim.aquatrack.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import tn.isim.aquatrack.databinding.ActivityParametresBinding;

public class ParametresActivity extends AppCompatActivity {

    private ActivityParametresBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityParametresBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Retour vers l'accueil
        binding.btnRetourAccueil.setOnClickListener(v -> finish());
    }
}