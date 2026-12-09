package tn.isim.aquatrack.ui;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import tn.isim.aquatrack.R;
import tn.isim.aquatrack.data.entity.Journee;
import tn.isim.aquatrack.databinding.ActivityDetailJourneeBinding;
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
        adapter = new PriseAdapter();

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

    // Confirmation de la suppression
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