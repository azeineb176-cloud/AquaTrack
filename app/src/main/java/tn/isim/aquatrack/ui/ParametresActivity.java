package tn.isim.aquatrack.ui;

import android.os.Bundle;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import tn.isim.aquatrack.R;
import tn.isim.aquatrack.data.entity.Journee;
import tn.isim.aquatrack.databinding.ActivityParametresBinding;
import tn.isim.aquatrack.util.DateUtil;
import tn.isim.aquatrack.util.PreferencesUtilisateur;
import tn.isim.aquatrack.viewmodel.JourneeViewModel;

public class ParametresActivity extends AppCompatActivity {

    private ActivityParametresBinding binding;

    private JourneeViewModel viewModel;

    private Journee journeeActuelle;

    private PreferencesUtilisateur preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityParametresBinding.inflate(
                getLayoutInflater()
        );

        setContentView(binding.getRoot());

        preferences = new PreferencesUtilisateur(this);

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

        // Configurer la langue
        actualiserAffichageLangue();

        binding.txtLangue.setOnClickListener(v -> afficherDialogueLangue());

        // Configurer le tri
        actualiserAffichageTri();

        binding.txtTri.setOnClickListener(v -> afficherDialogueTri());

        // Retour vers l'accueil
        binding.btnRetourAccueil
                .setOnClickListener(v -> finish());
    }

    private void actualiserAffichageLangue() {

        String langue = preferences.getLangue();

        if (PreferencesUtilisateur.LANGUE_EN.equals(langue)) {

            binding.txtLangue.setText(R.string.parametres_anglais);

        } else {

            binding.txtLangue.setText(R.string.parametres_francais);
        }
    }

    private void afficherDialogueLangue() {

        CharSequence[] options = new CharSequence[] {
                getString(R.string.parametres_francais),
                getString(R.string.parametres_anglais)
        };

        int choixActuel = PreferencesUtilisateur.LANGUE_EN.equals(preferences.getLangue()) ? 1 : 0;

        new AlertDialog.Builder(this)
                .setTitle(R.string.parametres_langue)
                .setSingleChoiceItems(options, choixActuel, (dialog, which) -> {

                    String nouvelleLangue = (which == 1)
                            ? PreferencesUtilisateur.LANGUE_EN
                            : PreferencesUtilisateur.LANGUE_FR;

                    preferences.setLangue(nouvelleLangue);

                    dialog.dismiss();

                    recreate();
                })
                .setNegativeButton(R.string.action_annuler, null)
                .show();
    }

    private void actualiserAffichageTri() {

        String tri = preferences.getTri();

        if (PreferencesUtilisateur.TRI_ANCIEN.equals(tri)) {

            binding.txtTri.setText(R.string.parametres_tri_ancien);

        } else {

            binding.txtTri.setText(R.string.parametres_tri_recent);
        }
    }

    private void afficherDialogueTri() {

        CharSequence[] options = new CharSequence[] {
                getString(R.string.parametres_tri_recent),
                getString(R.string.parametres_tri_ancien)
        };

        int choixActuel = PreferencesUtilisateur.TRI_ANCIEN.equals(preferences.getTri()) ? 1 : 0;

        new AlertDialog.Builder(this)
                .setTitle(R.string.parametres_tri)
                .setSingleChoiceItems(options, choixActuel, (dialog, which) -> {

                    if (which == 0) {

                        preferences.setTri(PreferencesUtilisateur.TRI_RECENT);

                    } else if (which == 1) {

                        preferences.setTri(PreferencesUtilisateur.TRI_ANCIEN);
                    }

                    actualiserAffichageTri();

                    dialog.dismiss();
                })
                .setNegativeButton(R.string.action_annuler, null)
                .show();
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