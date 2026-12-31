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
import com.example.carnetdenote_2.data.model.Annee;
import com.example.carnetdenote_2.data.repository.CarnetRepository;

import java.util.List;

public class AnneeAdapter extends ArrayAdapter<Annee> {

    private final CarnetRepository repository;

    public AnneeAdapter(@NonNull Context context, @NonNull List<Annee> annees, @NonNull CarnetRepository repository) {
        super(context, 0, annees);
        this.repository = repository;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            view = LayoutInflater.from(getContext()).inflate(R.layout.item_annee, parent, false);
        }

        Annee annee = getItem(position);
        if (annee != null) {
            TextView tvLibelle = view.findViewById(R.id.tv_annee_libelle);
            TextView tvNbSemestres = view.findViewById(R.id.tv_annee_nb_semestres);

            tvLibelle.setText(annee.getLibelle());
            int count = repository.getSemestresParAnnee(annee.getId()).size();
            tvNbSemestres.setText(getContext().getResources().getQuantityString(
                    R.plurals.annees_nb_semestres, count, count
            ));
        }

        return view;
    }
}
