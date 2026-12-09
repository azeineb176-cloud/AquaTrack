package tn.isim.aquatrack.ui.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DateFormat;
import java.util.Date;

import tn.isim.aquatrack.R;
import tn.isim.aquatrack.data.entity.Prise;
import tn.isim.aquatrack.databinding.ItemPriseBinding;

public class PriseAdapter extends
        ListAdapter<Prise, PriseAdapter.PriseViewHolder> {

    // Comparaison des prises
    private static final DiffUtil.ItemCallback<Prise> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<Prise>() {

                @Override
                public boolean areItemsTheSame(
                        @NonNull Prise ancienne,
                        @NonNull Prise nouvelle) {

                    return ancienne.getIdPrise()
                            == nouvelle.getIdPrise();
                }

                @Override
                public boolean areContentsTheSame(
                        @NonNull Prise ancienne,
                        @NonNull Prise nouvelle) {

                    return ancienne.getIdJournee()
                            == nouvelle.getIdJournee()
                            && ancienne.getQuantiteMl()
                            == nouvelle.getQuantiteMl()
                            && ancienne.getHeure()
                            == nouvelle.getHeure();
                }
            };

    // Constructeur
    public PriseAdapter() {
        super(DIFF_CALLBACK);
    }

    @NonNull
    @Override
    public PriseViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        ItemPriseBinding binding =
                ItemPriseBinding.inflate(
                        LayoutInflater.from(parent.getContext()),
                        parent,
                        false
                );

        return new PriseViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(
            @NonNull PriseViewHolder holder,
            int position) {

        holder.bind(getItem(position));
    }

    public static class PriseViewHolder
            extends RecyclerView.ViewHolder {

        private final ItemPriseBinding binding;

        public PriseViewHolder(ItemPriseBinding binding) {

            super(binding.getRoot());

            this.binding = binding;
        }

        public void bind(Prise prise) {

            // Afficher la quantité consommée
            binding.txtQuantite.setText(
                    binding.getRoot().getContext().getString(
                            R.string.format_quantite_ml,
                            prise.getQuantiteMl()
                    )
            );

            // Transformer le timestamp en heure lisible
            String heureFormatee = DateFormat
                    .getTimeInstance(DateFormat.SHORT)
                    .format(new Date(prise.getHeure()));

            binding.txtHeure.setText(heureFormatee);
        }
    }
}