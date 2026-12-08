package tn.isim.aquatrack.ui;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import tn.isim.aquatrack.R;
import tn.isim.aquatrack.data.entity.Journee;
import tn.isim.aquatrack.databinding.ActivityDetailJourneeBinding;
import tn.isim.aquatrack.util.DateUtil;
import tn.isim.aquatrack.viewmodel.JourneeViewModel;

public class DetailJourneeActivity extends AppCompatActivity {

    public static final String EXTRA_ID_JOURNEE =
            "tn.isim.aquatrack.EXTRA_ID_JOURNEE";

    private ActivityDetailJourneeBinding binding;

    private JourneeViewModel viewModel;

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

        // Vérification de l'identifiant
        if (idJournee <= 0) {

            finish();
            return;
        }

        // Initialisation du ViewModel
        viewModel = new ViewModelProvider(this)
                .get(JourneeViewModel.class);

        // Observer la journée sélectionnée
        viewModel.getJourneeParId(idJournee)
                .observe(this, journee -> {

                    journeeSelectionnee = journee;

                    // Journée supprimée ou inexistante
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

        // Bouton supprimer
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

    // Vérifier si la journée peut être supprimée
    private boolean peutSupprimer() {

        return journeeSelectionnee != null
                && journeeSelectionnee.getDate()
                .compareTo(DateUtil.aujourdhui()) < 0;
    }

    // Actualiser l'état du bouton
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

    // Afficher une boîte de dialogue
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

    // Supprimer la journée dans Room
    private void supprimerJournee() {

        if (!peutSupprimer() || suppressionEnCours) {
            return;
        }

        suppressionEnCours = true;

        actualiserBoutonSuppression();

        viewModel.supprimer(journeeSelectionnee);
    }
}