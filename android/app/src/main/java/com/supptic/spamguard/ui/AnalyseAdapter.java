package com.supptic.spamguard.ui;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.supptic.spamguard.R;
import com.supptic.spamguard.data.HistoriqueAnalyse;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class AnalyseAdapter
        extends ListAdapter<HistoriqueAnalyse, AnalyseAdapter.AnalyseViewHolder> {
    private static final SimpleDateFormat HEURE =
            new SimpleDateFormat("HH:mm", Locale.getDefault());

    public AnalyseAdapter() {
        super(DIFF);
    }

    @NonNull
    @Override
    public AnalyseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_analyse, parent, false);
        return new AnalyseViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull AnalyseViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    static final class AnalyseViewHolder extends RecyclerView.ViewHolder {
        private final ImageView icone;
        private final TextView texte;
        private final TextView verdict;
        private final TextView heure;
        private final TextView pourcentage;

        AnalyseViewHolder(@NonNull View itemView) {
            super(itemView);
            icone = itemView.findViewById(R.id.ivIcone);
            texte = itemView.findViewById(R.id.tvTexte);
            verdict = itemView.findViewById(R.id.tvVerdict);
            heure = itemView.findViewById(R.id.tvHeure);
            pourcentage = itemView.findViewById(R.id.tvPourcentage);
        }

        void bind(HistoriqueAnalyse analyse) {
            boolean spam = analyse.isSpam();
            int couleurId = spam ? R.color.spam : R.color.ham;
            int fondId = spam ? R.color.spam_container : R.color.ham_container;
            int couleur = ContextCompat.getColor(itemView.getContext(), couleurId);
            int fond = ContextCompat.getColor(itemView.getContext(), fondId);

            icone.setImageResource(spam ? R.drawable.ic_spam : R.drawable.ic_safe);
            icone.setBackgroundTintList(ColorStateList.valueOf(fond));
            ImageViewCompat.setImageTintList(icone, ColorStateList.valueOf(couleur));

            texte.setText(analyse.getTexte());
            verdict.setText(spam ? R.string.spam_result : R.string.ham_result);
            verdict.setTextColor(couleur);
            heure.setText(HEURE.format(new Date(analyse.getDateEpochMillis())));

            double probabiliteSpam = analyse.getProbabiliteSpam();
            int confiance = (int) Math.round((spam ? probabiliteSpam : 1 - probabiliteSpam) * 100);
            pourcentage.setText(itemView.getContext().getString(
                    R.string.pourcentage_format,
                    confiance
            ));
            pourcentage.setTextColor(couleur);
        }
    }

    private static final DiffUtil.ItemCallback<HistoriqueAnalyse> DIFF =
            new DiffUtil.ItemCallback<HistoriqueAnalyse>() {
                @Override
                public boolean areItemsTheSame(
                        @NonNull HistoriqueAnalyse oldItem,
                        @NonNull HistoriqueAnalyse newItem
                ) {
                    return oldItem.getDateEpochMillis() == newItem.getDateEpochMillis()
                            && oldItem.getTexte().equals(newItem.getTexte());
                }

                @Override
                public boolean areContentsTheSame(
                        @NonNull HistoriqueAnalyse oldItem,
                        @NonNull HistoriqueAnalyse newItem
                ) {
                    return oldItem.isSpam() == newItem.isSpam()
                            && Double.compare(
                                    oldItem.getProbabiliteSpam(),
                                    newItem.getProbabiliteSpam()
                            ) == 0;
                }
            };
}
