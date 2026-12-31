package com.example.carnetdenote_2.ui.semestre;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.carnetdenote_2.R;
import com.example.carnetdenote_2.data.model.Annee;
import com.example.carnetdenote_2.data.model.Semestre;
import com.example.carnetdenote_2.data.repository.CarnetRepository;
import com.example.carnetdenote_2.data.repository.RepositoryProvider;
import com.example.carnetdenote_2.ui.adapter.SemestreAdapter;
import com.example.carnetdenote_2.ui.cours.CoursActivity;
import com.example.carnetdenote_2.util.EdgeToEdgeUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class SemestresActivity extends AppCompatActivity {

    public static final String EXTRA_ANNEE_ID = "extra_annee_id";

    private CarnetRepository repository;

    private final List<Annee> annees = new ArrayList<>();
    private final List<Semestre> semestres = new ArrayList<>();
    private ArrayAdapter<Annee> anneeAdapter;
    private SemestreAdapter semestreAdapter;

    private long anneeSelectionneeId = -1L;

    private ImageButton btnRetour;
    private MaterialButton btnAjouter;
    private LinearLayout llFiltreAnnee;
    private Spinner spAnnee;
    private ListView lvSemestres;
    private LinearLayout llVide;
    private TextView tvVideMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_semestres);
        EdgeToEdgeUtils.activer(this, R.id.main);

        RepositoryProvider.init(this);
        repository = RepositoryProvider.get();

        if (getIntent() != null) {
            anneeSelectionneeId = getIntent().getLongExtra(EXTRA_ANNEE_ID, -1L);
        }

        initVues();
        initEvenements();
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerAnnees();
    }

    private void initVues() {
        btnRetour = findViewById(R.id.btn_retour);
        btnAjouter = findViewById(R.id.btn_ajouter_semestre);
        llFiltreAnnee = findViewById(R.id.ll_filtre_annee);
        spAnnee = findViewById(R.id.sp_semestres_annee);
        lvSemestres = findViewById(R.id.lv_semestres);
        llVide = findViewById(R.id.ll_semestres_vide);
        tvVideMessage = findViewById(R.id.tv_semestres_vide_message);

        anneeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, annees);
        anneeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spAnnee.setAdapter(anneeAdapter);

        semestreAdapter = new SemestreAdapter(this, semestres, repository);
        lvSemestres.setAdapter(semestreAdapter);
    }

    private void initEvenements() {
        btnRetour.setOnClickListener(v -> finish());
        btnAjouter.setOnClickListener(v -> afficherDialogueAjout());

        spAnnee.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < annees.size()) {
                    anneeSelectionneeId = annees.get(position).getId();
                    chargerSemestres(anneeSelectionneeId);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        lvSemestres.setOnItemClickListener((parent, view, position, id) -> {
            Semestre semestre = semestres.get(position);
            Intent intent = new Intent(this, CoursActivity.class);
            intent.putExtra(CoursActivity.EXTRA_ANNEE_ID, anneeSelectionneeId);
            intent.putExtra(CoursActivity.EXTRA_SEMESTRE_ID, semestre.getId());
            startActivity(intent);
        });
    }

    private void chargerAnnees() {
        annees.clear();
        annees.addAll(repository.getAnnees());
        anneeAdapter.notifyDataSetChanged();

        if (annees.isEmpty()) {
            llFiltreAnnee.setVisibility(View.GONE);
            btnAjouter.setEnabled(false);
            semestres.clear();
            semestreAdapter.notifyDataSetChanged();
            lvSemestres.setVisibility(View.GONE);
            llVide.setVisibility(View.VISIBLE);
            tvVideMessage.setText(R.string.semestres_vide_annees);
            return;
        }

        llFiltreAnnee.setVisibility(View.VISIBLE);
        btnAjouter.setEnabled(true);

        int indexSelection = 0;
        for (int i = 0; i < annees.size(); i++) {
            if (annees.get(i).getId() == anneeSelectionneeId) {
                indexSelection = i;
                break;
            }
        }
        spAnnee.setSelection(indexSelection);
        anneeSelectionneeId = annees.get(indexSelection).getId();
        chargerSemestres(anneeSelectionneeId);
    }

    private void chargerSemestres(long anneeId) {
        semestres.clear();
        semestres.addAll(repository.getSemestresParAnnee(anneeId));
        semestreAdapter.notifyDataSetChanged();

        boolean vide = semestres.isEmpty();
        llVide.setVisibility(vide ? View.VISIBLE : View.GONE);
        lvSemestres.setVisibility(vide ? View.GONE : View.VISIBLE);
        if (vide) {
            tvVideMessage.setText(R.string.semestres_vide_message);
        }
    }

    private Annee getAnneeSelectionnee() {
        int pos = spAnnee.getSelectedItemPosition();
        if (pos >= 0 && pos < annees.size()) {
            return annees.get(pos);
        }
        return null;
    }

    private void afficherDialogueAjout() {
        Annee annee = getAnneeSelectionnee();
        if (annee == null) {
            Toast.makeText(this, R.string.semestres_erreur_aucune_annee, Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_ajout_semestre, null);
        TextView tvAnnee = dialogView.findViewById(R.id.tv_dialog_semestre_annee);
        EditText etLibelle = dialogView.findViewById(R.id.et_dialog_semestre);
        tvAnnee.setText(getString(R.string.semestres_dialog_annee_format, annee.getLibelle()));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.semestres_dialog_titre)
                .setView(dialogView)
                .setNegativeButton(R.string.action_annuler, null)
                .setPositiveButton(R.string.action_ajouter, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String libelle = String.valueOf(etLibelle.getText()).trim();

            if (libelle.isEmpty()) {
                etLibelle.setError(getString(R.string.semestres_erreur_vide));
                etLibelle.requestFocus();
                return;
            }

            if (existeDeja(annee.getId(), libelle)) {
                etLibelle.setError(getString(R.string.semestres_erreur_doublon));
                etLibelle.requestFocus();
                return;
            }

            repository.ajouterSemestre(annee.getId(), libelle);
            chargerSemestres(annee.getId());
            Toast.makeText(this, R.string.semestres_ajoute_succes, Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        }));

        dialog.show();
    }

    private boolean existeDeja(long anneeId, String libelle) {
        for (Semestre s : repository.getSemestresParAnnee(anneeId)) {
            if (s.getLibelle().equalsIgnoreCase(libelle)) {
                return true;
            }
        }
        return false;
    }
}
