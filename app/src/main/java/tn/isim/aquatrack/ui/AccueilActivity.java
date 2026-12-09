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
    private LiveData<Long> totalObserve;

    private Journee journeeActuelle;

    private String dateObservee;

    private long idTotalObserve = -1L;

    private long totalConsomme = 0L;

    private static final int OBJECTIF_PAR_DEFAUT = 2000;

    private int objectifActuel = OBJECTIF_PAR_DEFAUT;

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

        // Désactiver le bouton pendant le chargement
        binding.btnAjouterEau.setEnabled(false);

        // Ajouter une prise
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

        // Partager le bilan
        binding.btnPartager.setOnClickListener(
                v -> partagerBilan()
        );
    }

    @Override
    protected void onResume() {

        super.onResume();

        chargerJourneeActuelle();
    }

    // Charger la journée actuelle
    private void chargerJourneeActuelle() {

        String dateActuelle = DateUtil.aujourdhui();

        if (!dateActuelle.equals(dateObservee)) {

            if (journeeObservee != null) {
                journeeObservee.removeObservers(this);
            }

            arreterObservationTotal();

            dateObservee = dateActuelle;

            journeeActuelle = null;

            objectifActuel = OBJECTIF_PAR_DEFAUT;

            binding.btnAjouterEau.setEnabled(false);

            actualiserProgression();

            journeeObservee =
                    viewModel.observerJourneeParDate(dateActuelle);

            journeeObservee.observe(this, journee -> {

                journeeActuelle = journee;

                binding.btnAjouterEau.setEnabled(
                        journee != null
                );

                if (journee != null) {

                    objectifActuel = journee.getObjectifMl();

                    observerTotal(journee.getIdJournee());

                } else {

                    objectifActuel = OBJECTIF_PAR_DEFAUT;

                    arreterObservationTotal();
                }

                actualiserProgression();
            });
        }

        // Créer la journée si nécessaire
        viewModel.assurerJournee(
                dateActuelle,
                OBJECTIF_PAR_DEFAUT
        );
    }

    // Observer le total consommé depuis Room
    private void observerTotal(long idJournee) {

        // Éviter de créer plusieurs observateurs
        if (idTotalObserve == idJournee
                && totalObserve != null) {

            return;
        }

        arreterObservationTotal();

        idTotalObserve = idJournee;

        totalObserve =
                priseViewModel.getTotalParJournee(idJournee);

        totalObserve.observe(this, total -> {

            totalConsomme = total != null ? total : 0L;

            actualiserProgression();
        });
    }

    // Arrêter l'observation de l'ancienne journée
    private void arreterObservationTotal() {

        if (totalObserve != null) {

            totalObserve.removeObservers(this);

            totalObserve = null;
        }

        idTotalObserve = -1L;

        totalConsomme = 0L;
    }

    // Actualiser le compteur et la barre
    private void actualiserProgression() {

        // Afficher le total consommé
        binding.txtTotalConsomme.setText(
                getString(
                        R.string.format_quantite_ml,
                        totalConsomme
                )
        );

        // Afficher l'objectif quotidien
        binding.txtObjectifAccueil.setText(
                getString(
                        R.string.format_quantite_ml,
                        objectifActuel
                )
        );

        // Calculer le pourcentage
        long pourcentage = 0L;

        if (objectifActuel > 0) {

            pourcentage = Math.round(
                    totalConsomme * 100.0 / objectifActuel
            );
        }

        // Limiter la barre à 100 %
        binding.progressionEau.setProgress(
                (int) Math.max(
                        0L,
                        Math.min(pourcentage, 100L)
                )
        );

        // Afficher le pourcentage réel
        binding.txtPourcentage.setText(
                getString(
                        R.string.format_pourcentage,
                        pourcentage
                )
        );
    }

    // Afficher la boîte de dialogue d'ajout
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

    // Valider et enregistrer une prise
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

        // Vérifier la journée actuelle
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

        // Créer la nouvelle prise
        Prise nouvellePrise = new Prise(
                journeeActuelle.getIdJournee(),
                quantite,
                System.currentTimeMillis()
        );

        // Enregistrer dans Room
        priseViewModel.inserer(nouvellePrise);

        dialogue.dismiss();
    }

    // Partager le bilan d'hydratation de la journée
    private void partagerBilan() {

        if (journeeActuelle == null) {
            return;
        }

        String dateFormatee = DateUtil.formaterDate(journeeActuelle.getDate());

        long pourcentage = 0L;

        if (objectifActuel > 0) {

            pourcentage = Math.round(
                    totalConsomme * 100.0 / objectifActuel
            );
        }

        String message = getString(
                R.string.partager_message,
                dateFormatee,
                totalConsomme,
                objectifActuel,
                pourcentage
        );

        Intent intent = new Intent(Intent.ACTION_SEND);

        intent.setType("text/plain");

        intent.putExtra(
                Intent.EXTRA_SUBJECT,
                getString(R.string.partager_sujet)
        );

        intent.putExtra(
                Intent.EXTRA_TEXT,
                message
        );

        startActivity(
                Intent.createChooser(
                        intent,
                        getString(R.string.partager_titre)
                )
        );
    }
}