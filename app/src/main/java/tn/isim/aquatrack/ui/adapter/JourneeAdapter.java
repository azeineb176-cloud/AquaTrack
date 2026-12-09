package tn.isim.aquatrack.ui.adapter;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Objects;

import tn.isim.aquatrack.R;
import tn.isim.aquatrack.data.model.JourneeAvecTotal;
import tn.isim.aquatrack.databinding.ItemJourneeBinding;
import tn.isim.aquatrack.util.DateUtil;

public class JourneeAdapter extends
        ListAdapter<JourneeAvecTotal,
                JourneeAdapter.JourneeViewHolder> {

    public interface OnJourneeClickListener {

        void onJourneeClick(long idJournee);
    }

    private final OnJourneeClickListener listener;

    private static final
    DiffUtil.ItemCallback<JourneeAvecTotal> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<JourneeAvecTotal>() {

                @Override
                public boolean areItemsTheSame(
                        @NonNull JourneeAvecTotal ancienne,
                        @NonNull JourneeAvecTotal nouvelle) {

                    return ancienne.idJournee
                            == nouvelle.idJournee;
                }

                @Override
                public boolean areContentsTheSame(
                        @NonNull JourneeAvecTotal ancienne,
                        @NonNull JourneeAvecTotal nouvelle) {

                    return Objects.equals(
                            ancienne.date,
                            nouvelle.date
                    )
                            && ancienne.objectifMl
                            == nouvelle.objectifMl
                            && ancienne.totalMl
                            == nouvelle.totalMl;
                }
            };

    public JourneeAdapter(
            OnJourneeClickListener listener) {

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

        JourneeViewHolder holder =
                new JourneeViewHolder(binding);

        // Ouvrir le détail au clic
        binding.getRoot().setOnClickListener(v -> {

            int position =
                    holder.getBindingAdapterPosition();

            if (position != RecyclerView.NO_POSITION
                    && listener != null) {

                listener.onJourneeClick(
                        getItem(position).idJournee
                );
            }
        });

        return holder;
    }

    @Override
    public void onBindViewHolder(
            @NonNull JourneeViewHolder holder,
            int position) {

        holder.bind(getItem(position));
    }

    public static class JourneeViewHolder
            extends RecyclerView.ViewHolder {

        private final ItemJourneeBinding binding;

        public JourneeViewHolder(
                ItemJourneeBinding binding) {

            super(binding.getRoot());

            this.binding = binding;
        }

        public void bind(JourneeAvecTotal journee) {

            Context context =
                    binding.getRoot().getContext();

            // Date
            binding.txtDate.setText(
                    DateUtil.formaterDate(journee.date)
            );

            // Total consommé
            binding.txtTotal.setText(
                    context.getString(
                            R.string.format_quantite_ml,
                            journee.totalMl
                    )
            );

            // Objectif quotidien
            binding.txtObjectif.setText(
                    context.getString(
                            R.string.historique_format_objectif,
                            journee.objectifMl
                    )
            );

            // Calcul du pourcentage
            long pourcentage = 0L;

            if (journee.objectifMl > 0) {

                pourcentage = Math.round(
                        journee.totalMl * 100.0
                                / journee.objectifMl
                );
            }

            binding.txtPourcentage.setText(
                    context.getString(
                            R.string.format_pourcentage,
                            pourcentage
                    )
            );

            binding.progressionJournee.setProgress(
                    (int) Math.max(
                            0L,
                            Math.min(pourcentage, 100L)
                    )
            );

            // Vérifier si l'objectif est atteint
            boolean objectifAtteint =
                    journee.objectifMl > 0
                            && journee.totalMl
                            >= journee.objectifMl;

            binding.txtEtatObjectif.setText(
                    objectifAtteint
                            ? R.string.historique_objectif_atteint
                            : R.string.historique_objectif_non_atteint
            );

            // Couleur de l'état
            int couleurEtat = ContextCompat.getColor(
                    context,
                    objectifAtteint
                            ? R.color.vert_objectif
                            : R.color.bleu_secondaire
            );

            binding.txtEtatObjectif.setTextColor(
                    couleurEtat
            );

            // Couleur de la barre
            int couleurBarre = ContextCompat.getColor(
                    context,
                    objectifAtteint
                            ? R.color.vert_objectif
                            : R.color.bleu_principal
            );

            binding.progressionJournee
                    .setProgressTintList(
                            ColorStateList.valueOf(couleurBarre)
                    );
        }
    }
}