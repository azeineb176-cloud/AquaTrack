package tn.isim.aquatrack.ui;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import tn.isim.aquatrack.databinding.ActivityDetailJourneeBinding;
import tn.isim.aquatrack.util.DateUtil;
import tn.isim.aquatrack.viewmodel.JourneeViewModel;

public class DetailJourneeActivity extends AppCompatActivity {

    public static final String EXTRA_ID_JOURNEE =
            "tn.isim.aquatrack.EXTRA_ID_JOURNEE";

    private ActivityDetailJourneeBinding binding;

    private JourneeViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        binding = ActivityDetailJourneeBinding.inflate(
                getLayoutInflater()
        );

        setContentView(binding.getRoot());

        // Récupération de l'identifiant transmis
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

        // Observer la journée sélectionnée dans Room
        viewModel.getJourneeParId(idJournee)
                .observe(this, journee -> {

                    if (journee == null) {

                        finish();
                        return;
                    }

                    binding.txtDateJournee.setText(
                            DateUtil.formaterDate(journee.getDate())
                    );
                });

        // Retour vers l'historique
        binding.btnRetourHistorique
                .setOnClickListener(v -> finish());
    }
}