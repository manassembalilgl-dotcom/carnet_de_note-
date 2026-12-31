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
import com.example.carnetdenote_2.data.model.Semestre;
import com.example.carnetdenote_2.data.repository.CarnetRepository;

import java.util.List;

public class SemestreAdapter extends ArrayAdapter<Semestre> {

    private final CarnetRepository repository;

    public SemestreAdapter(@NonNull Context context, @NonNull List<Semestre> semestres, @NonNull CarnetRepository repository) {
        super(context, 0, semestres);
        this.repository = repository;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(R.layout.item_semestre, parent, false);
        }

        Semestre semestre = getItem(position);
        if (semestre != null) {
            TextView tvLibelle = view.findViewById(R.id.tv_semestre_libelle);
            TextView tvNbCours = view.findViewById(R.id.tv_semestre_nb_cours);

            tvLibelle.setText(semestre.getLibelle());
            int count = repository.getCoursParSemestre(semestre.getId()).size();
            tvNbCours.setText(getContext().getResources().getQuantityString(
                    R.plurals.semestres_nb_cours, count, count
            ));
        }

        return view;
    }
}
