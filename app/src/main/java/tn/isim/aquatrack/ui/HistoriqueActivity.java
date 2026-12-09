package tn.isim.aquatrack.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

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

        // Initialisation du RecyclerView
        adapter = new JourneeAdapter(
                this::ouvrirDetailJournee
        );

        binding.recyclerJournees.setLayoutManager(
                new LinearLayoutManager(this)
        );

        binding.recyclerJournees.setAdapter(adapter);

        // Observer l'historique avec les totaux
        viewModel.getHistoriqueAvecTotaux()
                .observe(this, journees -> {

                    adapter.submitList(journees);

                    boolean listeVide =
                            journees == null
                                    || journees.isEmpty();

                    binding.etatVide.setVisibility(
                            listeVide
                                    ? View.VISIBLE
                                    : View.GONE
                    );

                    binding.recyclerJournees.setVisibility(
                            listeVide
                                    ? View.GONE
                                    : View.VISIBLE
                    );
                });

        // Retour à l'accueil
        binding.btnRetourAccueil.setOnClickListener(
                v -> finish()
        );
    }

    // Ouvrir le détail d'une journée
    private void ouvrirDetailJournee(long idJournee) {

        Intent intent = new Intent(
                HistoriqueActivity.this,
                DetailJourneeActivity.class
        );

        intent.putExtra(
                DetailJourneeActivity.EXTRA_ID_JOURNEE,
                idJournee
        );

        startActivity(intent);
    }
}