package tn.isim.aquatrack.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import java.text.DateFormat;
import java.util.Date;

import tn.isim.aquatrack.databinding.ActivityDetailJourneeBinding;

public class DetailJourneeActivity extends AppCompatActivity {

    public static final String EXTRA_DATE =
            "tn.isim.aquatrack.EXTRA_DATE";

    private ActivityDetailJourneeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityDetailJourneeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Vérification de la présence de la date
        if (!getIntent().hasExtra(EXTRA_DATE)) {
            finish();
            return;
        }

        // Récupération de la date transmise par l'Intent
        long date = getIntent().getLongExtra(EXTRA_DATE, 0L);

        // Formatage de la date
        String dateFormatee = DateFormat
                .getDateInstance(DateFormat.LONG)
                .format(new Date(date));

        binding.txtDateJournee.setText(dateFormatee);

        // Retour vers l'historique
        binding.btnRetourHistorique.setOnClickListener(v -> finish());
    }
}