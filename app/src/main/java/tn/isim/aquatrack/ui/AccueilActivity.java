package tn.isim.aquatrack.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;

import tn.isim.aquatrack.R;
import tn.isim.aquatrack.data.entity.Journee;
import tn.isim.aquatrack.databinding.ActivityMainBinding;
import tn.isim.aquatrack.util.DateUtil;
import tn.isim.aquatrack.viewmodel.JourneeViewModel;

public class AccueilActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    private JourneeViewModel viewModel;

    private LiveData<Journee> journeeObservee;

    private String dateObservee;

    private static final int OBJECTIF_PAR_DEFAUT = 2000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialisation du ViewModel
        viewModel = new ViewModelProvider(this)
                .get(JourneeViewModel.class);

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

    @Override
    protected void onResume() {
        super.onResume();

        chargerJourneeActuelle();
    }

    private void chargerJourneeActuelle() {

        // Récupérer la date actuelle
        String dateActuelle = DateUtil.aujourdhui();

        // Observer la journée actuelle
        if (!dateActuelle.equals(dateObservee)) {

            if (journeeObservee != null) {
                journeeObservee.removeObservers(this);
            }

            dateObservee = dateActuelle;

            journeeObservee =
                    viewModel.observerJourneeParDate(dateActuelle);

            journeeObservee.observe(this, journee -> {

                if (journee != null) {

                    binding.txtObjectifAccueil.setText(
                            getString(
                                    R.string.format_quantite_ml,
                                    journee.getObjectifMl()
                            )
                    );

                } else {

                    binding.txtObjectifAccueil.setText(
                            getString(
                                    R.string.format_quantite_ml,
                                    OBJECTIF_PAR_DEFAUT
                            )
                    );
                }
            });
        }

        // Créer la journée si elle n'existe pas
        Journee nouvelleJournee = new Journee(
                dateActuelle,
                OBJECTIF_PAR_DEFAUT
        );

        viewModel.inserer(nouvelleJournee);
    }
}