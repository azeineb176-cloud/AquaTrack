package tn.isim.aquatrack.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import tn.isim.aquatrack.R;
import tn.isim.aquatrack.data.entity.Journee;
import tn.isim.aquatrack.databinding.ItemJourneeBinding;
import tn.isim.aquatrack.util.DateUtil;

public class JourneeAdapter extends
        ListAdapter<Journee, JourneeAdapter.JourneeViewHolder> {

    // Interface pour transmettre le clic à l'Activity
    public interface OnJourneeClickListener {

        void onJourneeClick(Journee journee);
    }

    private final OnJourneeClickListener listener;

    // Comparaison des éléments de la liste
    private static final DiffUtil.ItemCallback<Journee> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Journee>() {

                @Override
                public boolean areItemsTheSame(
                        @NonNull Journee ancienne,
                        @NonNull Journee nouvelle) {

                    return ancienne.getIdJournee()
                            == nouvelle.getIdJournee();
                }

                @Override
                public boolean areContentsTheSame(
                        @NonNull Journee ancienne,
                        @NonNull Journee nouvelle) {

                    return ancienne.getDate().equals(nouvelle.getDate())
                            && ancienne.getObjectifMl()
                            == nouvelle.getObjectifMl();
                }
            };

    // Constructeur
    public JourneeAdapter(OnJourneeClickListener listener) {

        super(DIFF_CALLBACK);

        this.listener = listener;
    }

    @NonNull
    @Override
    public JourneeViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        ItemJourneeBinding binding =
                ItemJourneeBinding.inflate(
                        LayoutInflater.from(parent.getContext()),
                        parent,
                        false
                );

        return new JourneeViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(
            @NonNull JourneeViewHolder holder,
            int position) {

        Journee journee = getItem(position);

        holder.bind(journee);
    }

    // ViewHolder
    public class JourneeViewHolder
            extends RecyclerView.ViewHolder {

        private final ItemJourneeBinding binding;

        public JourneeViewHolder(ItemJourneeBinding binding) {

            super(binding.getRoot());

            this.binding = binding;
        }

        public void bind(Journee journee) {

            // Afficher la date
            binding.txtDate.setText(
                    DateUtil.formaterDate(journee.getDate())
            );

            // Afficher l'objectif
            binding.txtObjectif.setText(
                    binding.getRoot().getContext().getString(
                            R.string.format_quantite_ml,
                            journee.getObjectifMl()
                    )
            );

            // Transmettre le clic à l'Activity
            binding.getRoot().setOnClickListener(v -> {

                int position = getBindingAdapterPosition();

                if (position != RecyclerView.NO_POSITION) {

                    listener.onJourneeClick(getItem(position));
                }
            });
        }
    }
}