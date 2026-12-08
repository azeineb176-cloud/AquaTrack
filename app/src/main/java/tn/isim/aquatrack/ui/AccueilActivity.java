package tn.isim.aquatrack.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;

import tn.isim.aquatrack.R;
import tn.isim.aquatrack.data.entity.Journee;
import tn.isim.aquatrack.data.entity.Prise;
import tn.isim.aquatrack.databinding.ActivityMainBinding;
import tn.isim.aquatrack.databinding.DialogAjoutPriseBinding;
import tn.isim.aquatrack.util.DateUtil;
import tn.isim.aquatrack.viewmodel.JourneeViewModel;
import tn.isim.aquatrack.viewmodel.PriseViewModel;

public class AccueilActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    private JourneeViewModel viewModel;

    private PriseViewModel priseViewModel;

    private LiveData<Journee> journeeObservee;

    private Journee journeeActuelle;

    private String dateObservee;

    private static final int OBJECTIF_PAR_DEFAUT = 2000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(
                getLayoutInflater()
        );

        setContentView(binding.getRoot());

        // Initialisation des ViewModels
        viewModel = new ViewModelProvider(this)
                .get(JourneeViewModel.class);

        priseViewModel = new ViewModelProvider(this)
                .get(PriseViewModel.class);

        // Désactiver l'ajout pendant le chargement
        binding.btnAjouterEau.setEnabled(false);

        // Bouton Ajouter de l'eau
        binding.btnAjouterEau.setOnClickListener(
                v -> afficherDialogueAjout()
        );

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

    // Charger la journée actuelle depuis Room
    private void chargerJourneeActuelle() {

        String dateActuelle = DateUtil.aujourdhui();

        if (!dateActuelle.equals(dateObservee)) {

            if (journeeObservee != null) {
                journeeObservee.removeObservers(this);
            }

            dateObservee = dateActuelle;

            journeeActuelle = null;

            binding.btnAjouterEau.setEnabled(false);

            journeeObservee =
                    viewModel.observerJourneeParDate(dateActuelle);

            journeeObservee.observe(this, journee -> {

                journeeActuelle = journee;

                binding.btnAjouterEau.setEnabled(
                        journee != null
                );

                int objectif = journee != null
                        ? journee.getObjectifMl()
                        : OBJECTIF_PAR_DEFAUT;

                binding.txtObjectifAccueil.setText(
                        getString(
                                R.string.format_quantite_ml,
                                objectif
                        )
                );
            });
        }

        // Créer la journée si nécessaire
        viewModel.assurerJournee(
                dateActuelle,
                OBJECTIF_PAR_DEFAUT
        );
    }

    // Afficher la boîte de dialogue
    private void afficherDialogueAjout() {

        if (journeeActuelle == null
                || !journeeActuelle.getDate()
                .equals(DateUtil.aujourdhui())) {

            chargerJourneeActuelle();

            Toast.makeText(
                    this,
                    R.string.prise_journee_indisponible,
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        DialogAjoutPriseBinding dialogueBinding =
                DialogAjoutPriseBinding.inflate(
                        getLayoutInflater()
                );

        AlertDialog dialogue =
                new AlertDialog.Builder(this)

                        .setTitle(R.string.prise_ajout_titre)

                        .setView(dialogueBinding.getRoot())

                        .setNegativeButton(
                                R.string.action_annuler,
                                null
                        )

                        .setPositiveButton(
                                R.string.prise_action_ajouter,
                                null
                        )

                        .create();

        dialogue.setOnShowListener(v -> {

            dialogue.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(bouton ->
                            enregistrerPrise(
                                    dialogueBinding,
                                    dialogue
                            )
                    );
        });

        dialogue.show();
    }

    // Valider et enregistrer la prise
    private void enregistrerPrise(
            DialogAjoutPriseBinding dialogueBinding,
            AlertDialog dialogue) {

        String saisie = dialogueBinding.editQuantite
                .getText()
                .toString()
                .trim();

        // Vérifier la saisie vide
        if (saisie.isEmpty()) {

            dialogueBinding.editQuantite.setError(
                    getString(R.string.prise_erreur_vide)
            );

            return;
        }

        int quantite;

        // Convertir la quantité en entier
        try {

            quantite = Integer.parseInt(saisie);

        } catch (NumberFormatException e) {

            dialogueBinding.editQuantite.setError(
                    getString(R.string.prise_erreur_invalide)
            );

            return;
        }

        // Vérifier la quantité
        if (quantite < 1 || quantite > 10000) {

            dialogueBinding.editQuantite.setError(
                    getString(R.string.prise_erreur_invalide)
            );

            return;
        }

        // Vérifier que la journée est toujours disponible
        if (journeeActuelle == null
                || !journeeActuelle.getDate()
                .equals(DateUtil.aujourdhui())) {

            dialogue.dismiss();

            chargerJourneeActuelle();

            Toast.makeText(
                    this,
                    R.string.prise_journee_indisponible,
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Créer la prise d'eau
        Prise nouvellePrise = new Prise(
                journeeActuelle.getIdJournee(),
                quantite,
                System.currentTimeMillis()
        );

        // Enregistrer la prise dans Room
        priseViewModel.inserer(nouvellePrise);

        dialogue.dismiss();
    }
}