package tn.isim.aquatrack.ui;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import tn.isim.aquatrack.R;
import tn.isim.aquatrack.data.entity.Journee;
import tn.isim.aquatrack.data.entity.Prise;
import tn.isim.aquatrack.databinding.ActivityDetailJourneeBinding;
import tn.isim.aquatrack.databinding.DialogAjoutPriseBinding;
import tn.isim.aquatrack.ui.adapter.PriseAdapter;
import tn.isim.aquatrack.util.DateUtil;
import tn.isim.aquatrack.viewmodel.JourneeViewModel;
import tn.isim.aquatrack.viewmodel.PriseViewModel;

public class DetailJourneeActivity extends AppCompatActivity {

    public static final String EXTRA_ID_JOURNEE =
            "tn.isim.aquatrack.EXTRA_ID_JOURNEE";

    private ActivityDetailJourneeBinding binding;

    private JourneeViewModel viewModel;
    private PriseViewModel priseViewModel;

    private PriseAdapter adapter;

    private Journee journeeSelectionnee;

    private boolean suppressionEnCours = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        binding = ActivityDetailJourneeBinding.inflate(
                getLayoutInflater()
        );

        setContentView(binding.getRoot());

        // Récupération de l'identifiant
        long idJournee = getIntent().getLongExtra(
                EXTRA_ID_JOURNEE,
                -1L
        );

        if (idJournee <= 0) {

            finish();
            return;
        }

        // Initialisation des ViewModels
        viewModel = new ViewModelProvider(this)
                .get(JourneeViewModel.class);

        priseViewModel = new ViewModelProvider(this)
                .get(PriseViewModel.class);

        // Configuration du RecyclerView
        adapter = new PriseAdapter(
                this::afficherActionsPrise
        );
        binding.recyclerPrises.setLayoutManager(
                new LinearLayoutManager(this)
        );

        binding.recyclerPrises.setAdapter(adapter);

        // Observer la journée sélectionnée
        viewModel.getJourneeParId(idJournee)
                .observe(this, journee -> {

                    journeeSelectionnee = journee;

                    if (journee == null) {

                        finish();
                        return;
                    }

                    // Afficher la date
                    binding.txtDateJournee.setText(
                            DateUtil.formaterDate(journee.getDate())
                    );

                    // Afficher l'objectif
                    binding.txtObjectifJournee.setText(
                            getString(
                                    R.string.format_quantite_ml,
                                    journee.getObjectifMl()
                            )
                    );

                    actualiserBoutonSuppression();
                });

        // Observer les prises de la journée
        priseViewModel.getPrisesParJournee(idJournee)
                .observe(this, prises -> {

                    adapter.submitList(prises);

                    boolean listeVide =
                            prises == null || prises.isEmpty();

                    binding.etatVidePrises.setVisibility(
                            listeVide ? View.VISIBLE : View.GONE
                    );

                    binding.recyclerPrises.setVisibility(
                            listeVide ? View.GONE : View.VISIBLE
                    );
                });

        // Supprimer la journée
        binding.btnSupprimerJournee.setOnClickListener(
                v -> confirmerSuppression()
        );

        // Retour vers l'historique
        binding.btnRetourHistorique.setOnClickListener(
                v -> finish()
        );
    }

    @Override
    protected void onResume() {

        super.onResume();

        actualiserBoutonSuppression();
    }

    // Afficher les actions disponibles pour une prise (Modifier / Supprimer)
    private void afficherActionsPrise(Prise prise) {

        if (prise == null) {
            return;
        }

        CharSequence[] options = new CharSequence[] {
                getString(R.string.prise_action_modifier),
                getString(R.string.prise_action_supprimer)
        };

        new AlertDialog.Builder(this)
                .setTitle(R.string.prise_actions_titre)
                .setItems(options, (dialog, which) -> {

                    if (which == 0) {
                        afficherDialogueModificationPrise(prise);
                    } else if (which == 1) {
                        confirmerSuppressionPrise(prise);
                    }
                })
                .setNegativeButton(
                        R.string.action_annuler,
                        (dialog, which) -> dialog.dismiss()
                )
                .show();
    }

    // Boîte de dialogue pour modifier une prise
    private void afficherDialogueModificationPrise(Prise prise) {

        if (prise == null) {
            return;
        }

        DialogAjoutPriseBinding dialogueBinding =
                DialogAjoutPriseBinding.inflate(
                        getLayoutInflater()
                );

        dialogueBinding.editQuantite.setText(
                String.valueOf(prise.getQuantiteMl())
        );

        AlertDialog dialogue =
                new AlertDialog.Builder(this)
                        .setTitle(R.string.prise_modification_titre)
                        .setView(dialogueBinding.getRoot())
                        .setNegativeButton(
                                R.string.action_annuler,
                                null
                        )
                        .setPositiveButton(
                                R.string.prise_action_enregistrer,
                                null
                        )
                        .create();

        dialogue.setOnShowListener(v -> {

            dialogue.getButton(AlertDialog.BUTTON_POSITIVE)
                    .setOnClickListener(bouton ->
                            enregistrerModificationPrise(
                                    prise,
                                    dialogueBinding,
                                    dialogue
                            )
                    );
        });

        dialogue.show();
    }

    // Valider et enregistrer la modification d'une prise
    private void enregistrerModificationPrise(
            Prise prise,
            DialogAjoutPriseBinding dialogueBinding,
            AlertDialog dialogue) {

        String saisie = dialogueBinding.editQuantite
                .getText()
                .toString()
                .trim();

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

        if (quantite < 1 || quantite > 10000) {

            dialogueBinding.editQuantite.setError(
                    getString(R.string.prise_erreur_invalide)
            );

            return;
        }

        prise.setQuantiteMl(quantite);

        priseViewModel.modifier(prise);

        dialogue.dismiss();
    }

    // Boîte de dialogue pour confirmer la suppression d'une prise
    private void confirmerSuppressionPrise(Prise prise) {

        if (prise == null) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.prise_suppression_titre)
                .setMessage(R.string.prise_suppression_message)
                .setNegativeButton(
                        R.string.action_annuler,
                        (dialog, which) -> dialog.dismiss()
                )
                .setPositiveButton(
                        R.string.action_supprimer,
                        (dialog, which) -> priseViewModel.supprimer(prise)
                )
                .show();
    }

    // Vérifier si la suppression est autorisée
    private boolean peutSupprimer() {

        return journeeSelectionnee != null
                && journeeSelectionnee.getDate()
                .compareTo(DateUtil.aujourdhui()) < 0;
    }

    // Actualiser le bouton de suppression
    private void actualiserBoutonSuppression() {

        boolean autorisee = peutSupprimer();

        binding.btnSupprimerJournee.setEnabled(
                autorisee && !suppressionEnCours
        );

        binding.txtSuppressionInterdite.setVisibility(
                journeeSelectionnee != null && !autorisee
                        ? View.VISIBLE
                        : View.GONE
        );
    }

    // Confirmation de la suppression de la journée
    private void confirmerSuppression() {

        if (!peutSupprimer() || suppressionEnCours) {
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(R.string.suppression_titre)
                .setMessage(R.string.suppression_message)

                .setNegativeButton(
                        R.string.action_annuler,
                        (dialog, which) -> dialog.dismiss()
                )

                .setPositiveButton(
                        R.string.action_supprimer,
                        (dialog, which) -> supprimerJournee()
                )

                .show();
    }

    // Supprimer la journée
    private void supprimerJournee() {

        if (!peutSupprimer() || suppressionEnCours) {
            return;
        }

        suppressionEnCours = true;

        actualiserBoutonSuppression();

        viewModel.supprimer(journeeSelectionnee);
    }
}