package com.example.carnetdenote_2.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.carnetdenote_2.R;
import com.example.carnetdenote_2.data.model.Cours;
import com.example.carnetdenote_2.data.repository.CarnetRepository;
import com.example.carnetdenote_2.util.UiFormatUtils;

import java.util.List;

public class CoursAdapter extends ArrayAdapter<Cours> {

    private final CarnetRepository repository;

    public CoursAdapter(@NonNull Context context, @NonNull List<Cours> coursList, @NonNull CarnetRepository repository) {
        super(context, 0, coursList);
        this.repository = repository;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(R.layout.item_cours, parent, false);
        }

        Cours cours = getItem(position);
        if (cours != null) {
            TextView tvNom = view.findViewById(R.id.tv_cours_nom);
            TextView tvCredits = view.findViewById(R.id.tv_cours_credits);
            TextView tvNote = view.findViewById(R.id.tv_cours_note);
            TextView tvMention = view.findViewById(R.id.tv_cours_mention);

            tvNom.setText(cours.getNom());
            int creditsRes = cours.getCredits() == 1 ? R.string.cours_credit_singulier : R.string.cours_credits_format;
            tvCredits.setText(getContext().getString(creditsRes, cours.getCredits()));
            tvNote.setText(UiFormatUtils.formaterNoteSur20(cours.getNote()));
            tvMention.setText(repository.getMention(cours.getNote()));
            UiFormatUtils.appliquerCouleurBadge(tvMention, cours.getNote());
        }

        return view;
    }
}
