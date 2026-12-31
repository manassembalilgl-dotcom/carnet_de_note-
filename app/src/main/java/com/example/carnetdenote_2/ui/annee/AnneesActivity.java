package com.example.carnetdenote_2.ui.annee;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.carnetdenote_2.R;
import com.example.carnetdenote_2.data.model.Annee;
import com.example.carnetdenote_2.data.repository.CarnetRepository;
import com.example.carnetdenote_2.data.repository.RepositoryProvider;
import com.example.carnetdenote_2.ui.adapter.AnneeAdapter;
import com.example.carnetdenote_2.ui.semestre.SemestresActivity;
import com.example.carnetdenote_2.util.EdgeToEdgeUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class AnneesActivity extends AppCompatActivity {

    private CarnetRepository repository;
    private AnneeAdapter adapter;
    private final List<Annee> annees = new ArrayList<>();

    private ImageButton btnRetour;
    private MaterialButton btnAjouter;
    private ListView lvAnnees;
    private LinearLayout llVide;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_annees);
        EdgeToEdgeUtils.activer(this, R.id.main);

        RepositoryProvider.init(this);
        repository = RepositoryProvider.get();

        initVues();
        initEvenements();
    }

    @Override
    protected void onResume() {
        super.onResume();
        rafraichirListe();
    }

    private void initVues() {
        btnRetour = findViewById(R.id.btn_retour);
        btnAjouter = findViewById(R.id.btn_ajouter_annee);
        lvAnnees = findViewById(R.id.lv_annees);
        llVide = findViewById(R.id.ll_annees_vide);

        adapter = new AnneeAdapter(this, annees, repository);
        lvAnnees.setAdapter(adapter);
    }

    private void initEvenements() {
        btnRetour.setOnClickListener(v -> finish());
        btnAjouter.setOnClickListener(v -> afficherDialogueAjout());

        lvAnnees.setOnItemClickListener((parent, view, position, id) -> {
            Annee annee = annees.get(position);
            Intent intent = new Intent(this, SemestresActivity.class);
            intent.putExtra(SemestresActivity.EXTRA_ANNEE_ID, annee.getId());
            startActivity(intent);
        });
    }

    private void rafraichirListe() {
        annees.clear();
        annees.addAll(repository.getAnnees());
        adapter.notifyDataSetChanged();

        boolean vide = annees.isEmpty();
        llVide.setVisibility(vide ? View.VISIBLE : View.GONE);
        lvAnnees.setVisibility(vide ? View.GONE : View.VISIBLE);
    }

    private void afficherDialogueAjout() {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_ajout_annee, null);
        EditText etLibelle = dialogView.findViewById(R.id.et_dialog_annee);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.annees_dialog_titre)
                .setView(dialogView)
                .setNegativeButton(R.string.action_annuler, null)
                .setPositiveButton(R.string.action_ajouter, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String libelle = String.valueOf(etLibelle.getText()).trim();

            if (libelle.isEmpty()) {
                etLibelle.setError(getString(R.string.annees_erreur_vide));
                etLibelle.requestFocus();
                return;
            }

            if (existeDeja(libelle)) {
                etLibelle.setError(getString(R.string.annees_erreur_doublon));
                etLibelle.requestFocus();
                return;
            }

            repository.ajouterAnnee(libelle);
            rafraichirListe();
            Toast.makeText(this, R.string.annees_ajoute_succes, Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        }));

        dialog.show();
    }

    private boolean existeDeja(String libelle) {
        for (Annee a : repository.getAnnees()) {
            if (a.getLibelle().equalsIgnoreCase(libelle)) {
                return true;
            }
        }
        return false;
    }
}
