package tn.isim.aquatrack.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import tn.isim.aquatrack.R;
import tn.isim.aquatrack.data.entity.Journee;
import tn.isim.aquatrack.databinding.ActivityParametresBinding;
import tn.isim.aquatrack.util.DateUtil;
import tn.isim.aquatrack.viewmodel.JourneeViewModel;

public class ParametresActivity extends AppCompatActivity {

    private ActivityParametresBinding binding;

    private JourneeViewModel viewModel;

    private Journee journeeActuelle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityParametresBinding.inflate(
                getLayoutInflater()
        );

        setContentView(binding.getRoot());

        // Initialisation du ViewModel
        viewModel = new ViewModelProvider(this)
                .get(JourneeViewModel.class);

        // Récupérer la date actuelle
        String dateActuelle = DateUtil.aujourdhui();

        // Observer la journée enregistrée dans Room
        viewModel.observerJourneeParDate(dateActuelle)
                .observe(this, journee -> {

                    journeeActuelle = journee;

                    binding.btnEnregistrerObjectif
                            .setEnabled(journee != null);

                    if (journee != null) {

                        binding.txtObjectif.setText(
                                getString(
                                        R.string.format_quantite_ml,
                                        journee.getObjectifMl()
                                )
                        );
                    }
                });

        // Enregistrer le nouvel objectif
        binding.btnEnregistrerObjectif
                .setOnClickListener(v -> enregistrerObjectif());

        // Retour vers l'accueil
        binding.btnRetourAccueil
                .setOnClickListener(v -> finish());
    }

    private void enregistrerObjectif() {

        // Vérifier que la journée est disponible
        if (journeeActuelle == null) {
            return;
        }

        // Récupération de la saisie
        String saisie = binding.editObjectif
                .getText()
                .toString()
                .trim();

        // Vérification de la saisie vide
        if (saisie.isEmpty()) {

            binding.editObjectif.setError(
                    getString(R.string.erreur_objectif_vide)
            );

            return;
        }

        int nouvelObjectif;

        // Conversion de la saisie en entier
        try {

            nouvelObjectif = Integer.parseInt(saisie);

        } catch (NumberFormatException e) {

            binding.editObjectif.setError(
                    getString(R.string.erreur_objectif_invalide)
            );

            return;
        }

        // Vérification de l'intervalle autorisé
        if (nouvelObjectif < 1 || nouvelObjectif > 10000) {

            binding.editObjectif.setError(
                    getString(R.string.erreur_objectif_invalide)
            );

            return;
        }

        // Création de la journée modifiée
        Journee journeeModifiee = new Journee(
                journeeActuelle.getDate(),
                nouvelObjectif
        );

        // Conserver le même identifiant
        journeeModifiee.setIdJournee(
                journeeActuelle.getIdJournee()
        );

        // Mise à jour dans Room via le ViewModel
        viewModel.modifier(journeeModifiee);

        binding.editObjectif.setError(null);
    }
}