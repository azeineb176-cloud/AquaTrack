package tn.isim.aquatrack.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import tn.isim.aquatrack.data.entity.Journee;
import tn.isim.aquatrack.databinding.ActivityHistoriqueBinding;
import tn.isim.aquatrack.ui.adapter.JourneeAdapter;
import tn.isim.aquatrack.viewmodel.JourneeViewModel;

public class HistoriqueActivity extends AppCompatActivity {

    private ActivityHistoriqueBinding binding;

    private JourneeViewModel viewModel;

    private JourneeAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        binding = ActivityHistoriqueBinding.inflate(
                getLayoutInflater()
        );

        setContentView(binding.getRoot());

        // Initialisation du ViewModel
        viewModel = new ViewModelProvider(this)
                .get(JourneeViewModel.class);

        // Initialisation de l'Adapter
        adapter = new JourneeAdapter(this::ouvrirDetail);

        // Configuration du RecyclerView
        binding.recyclerJournees.setLayoutManager(
                new LinearLayoutManager(this)
        );

        binding.recyclerJournees.setAdapter(adapter);

        // Observer les journées enregistrées dans Room
        viewModel.getToutesLesJournees()
                .observe(this, journees -> {

                    adapter.submitList(journees);

                    boolean listeVide =
                            journees == null || journees.isEmpty();

                    binding.etatVide.setVisibility(
                            listeVide ? View.VISIBLE : View.GONE
                    );

                    binding.recyclerJournees.setVisibility(
                            listeVide ? View.GONE : View.VISIBLE
                    );
                });

        // Retour vers l'accueil
        binding.btnRetourAccueil
                .setOnClickListener(v -> finish());
    }

    // Ouvrir le détail de la journée sélectionnée
    private void ouvrirDetail(Journee journee) {

        Intent intent = new Intent(
                HistoriqueActivity.this,
                DetailJourneeActivity.class
        );

        // Transmettre l'identifiant réel de la journée
        intent.putExtra(
                DetailJourneeActivity.EXTRA_ID_JOURNEE,
                journee.getIdJournee()
        );

        startActivity(intent);
    }
}