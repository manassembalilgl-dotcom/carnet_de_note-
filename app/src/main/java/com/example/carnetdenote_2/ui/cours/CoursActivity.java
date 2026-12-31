package com.example.carnetdenote_2.ui.cours;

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
import com.example.carnetdenote_2.data.model.Cours;
import com.example.carnetdenote_2.data.model.Semestre;
import com.example.carnetdenote_2.data.repository.CarnetRepository;
import com.example.carnetdenote_2.data.repository.RepositoryProvider;
import com.example.carnetdenote_2.ui.adapter.CoursAdapter;
import com.example.carnetdenote_2.util.EdgeToEdgeUtils;
import com.example.carnetdenote_2.util.UiFormatUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class CoursActivity extends AppCompatActivity {

    public static final String EXTRA_ANNEE_ID = "extra_annee_id";
    public static final String EXTRA_SEMESTRE_ID = "extra_semestre_id";

    private CarnetRepository repository;

    private final List<Annee> annees = new ArrayList<>();
    private final List<Semestre> semestres = new ArrayList<>();
    private final List<Cours> coursList = new ArrayList<>();

    private ArrayAdapter<Annee> anneeAdapter;
    private ArrayAdapter<Semestre> semestreAdapter;
    private CoursAdapter coursAdapter;

    private long anneeSelectionneeId = -1L;
    private long semestreSelectionneId = -1L;

    private ImageButton btnRetour;
    private MaterialButton btnAjouter;
    private LinearLayout llFiltres;
    private LinearLayout llMoyennes;
    private Spinner spAnnee;
    private Spinner spSemestre;
    private TextView tvMoyenneSimple;
    private TextView tvMoyennePonderee;
    private TextView tvAstuceAppuiLong;
    private ListView lvCours;
    private LinearLayout llVide;
    private TextView tvVideMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cours);
        EdgeToEdgeUtils.activer(this, R.id.main);

        RepositoryProvider.init(this);
        repository = RepositoryProvider.get();

        if (getIntent() != null) {
            anneeSelectionneeId = getIntent().getLongExtra(EXTRA_ANNEE_ID, -1L);
            semestreSelectionneId = getIntent().getLongExtra(EXTRA_SEMESTRE_ID, -1L);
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
        btnAjouter = findViewById(R.id.btn_ajouter_cours);
        llFiltres = findViewById(R.id.ll_filtres_cours);
        llMoyennes = findViewById(R.id.ll_moyennes);
        spAnnee = findViewById(R.id.sp_cours_annee);
        spSemestre = findViewById(R.id.sp_cours_semestre);
        tvMoyenneSimple = findViewById(R.id.tv_moyenne_simple);
        tvMoyennePonderee = findViewById(R.id.tv_moyenne_ponderee);
        tvAstuceAppuiLong = findViewById(R.id.tv_astuce_appui_long);
        lvCours = findViewById(R.id.lv_cours);
        llVide = findViewById(R.id.ll_cours_vide);
        tvVideMessage = findViewById(R.id.tv_cours_vide_message);

        anneeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, annees);
        anneeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spAnnee.setAdapter(anneeAdapter);

        semestreAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, semestres);
        semestreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSemestre.setAdapter(semestreAdapter);

        coursAdapter = new CoursAdapter(this, coursList, repository);
        lvCours.setAdapter(coursAdapter);
    }

    private void initEvenements() {
        btnRetour.setOnClickListener(v -> finish());

        btnAjouter.setOnClickListener(v -> {
            Intent intent = new Intent(this, AjoutCoursActivity.class);
            intent.putExtra(AjoutCoursActivity.EXTRA_ANNEE_ID, anneeSelectionneeId);
            intent.putExtra(AjoutCoursActivity.EXTRA_SEMESTRE_ID, semestreSelectionneId);
            startActivity(intent);
        });

        spAnnee.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < annees.size()) {
                    long nouvelId = annees.get(position).getId();
                    if (nouvelId != anneeSelectionneeId) {
                        anneeSelectionneeId = nouvelId;
                        semestreSelectionneId = -1L;
                    }
                    chargerSemestres(anneeSelectionneeId);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        spSemestre.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < semestres.size()) {
                    semestreSelectionneId = semestres.get(position).getId();
                    chargerCours(semestreSelectionneId);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Appui long : Modifier ou Supprimer
        lvCours.setOnItemLongClickListener((parent, view, position, id) -> {
            Cours cours = coursList.get(position);
            afficherOptionsCours(cours);
            return true;
        });
    }

    private void chargerAnnees() {
        annees.clear();
        annees.addAll(repository.getAnnees());
        anneeAdapter.notifyDataSetChanged();

        if (annees.isEmpty()) {
            llFiltres.setVisibility(View.GONE);
            llMoyennes.setVisibility(View.GONE);
            tvAstuceAppuiLong.setVisibility(View.GONE);
            btnAjouter.setEnabled(false);
            lvCours.setVisibility(View.GONE);
            llVide.setVisibility(View.VISIBLE);
            tvVideMessage.setText(R.string.cours_vide_annees);
            return;
        }

        llFiltres.setVisibility(View.VISIBLE);
        llMoyennes.setVisibility(View.VISIBLE);

        int indexAnnee = 0;
        for (int i = 0; i < annees.size(); i++) {
            if (annees.get(i).getId() == anneeSelectionneeId) {
                indexAnnee = i;
                break;
            }
        }
        spAnnee.setSelection(indexAnnee);
        anneeSelectionneeId = annees.get(indexAnnee).getId();
        chargerSemestres(anneeSelectionneeId);
    }

    private void chargerSemestres(long anneeId) {
        semestres.clear();
        semestres.addAll(repository.getSemestresParAnnee(anneeId));
        semestreAdapter.notifyDataSetChanged();

        if (semestres.isEmpty()) {
            semestreSelectionneId = -1L;
            btnAjouter.setEnabled(false);
            coursList.clear();
            coursAdapter.notifyDataSetChanged();
            mettreAJourMoyennes();
            lvCours.setVisibility(View.GONE);
            tvAstuceAppuiLong.setVisibility(View.GONE);
            llVide.setVisibility(View.VISIBLE);
            tvVideMessage.setText(R.string.cours_vide_semestres);
            return;
        }

        btnAjouter.setEnabled(true);

        int indexSemestre = 0;
        for (int i = 0; i < semestres.size(); i++) {
            if (semestres.get(i).getId() == semestreSelectionneId) {
                indexSemestre = i;
                break;
            }
        }
        spSemestre.setSelection(indexSemestre);
        semestreSelectionneId = semestres.get(indexSemestre).getId();
        chargerCours(semestreSelectionneId);
    }

    private void chargerCours(long semestreId) {
        coursList.clear();
        coursList.addAll(repository.getCoursParSemestre(semestreId));
        coursAdapter.notifyDataSetChanged();
        mettreAJourMoyennes();

        boolean vide = coursList.isEmpty();
        llVide.setVisibility(vide ? View.VISIBLE : View.GONE);
        lvCours.setVisibility(vide ? View.GONE : View.VISIBLE);
        tvAstuceAppuiLong.setVisibility(vide ? View.GONE : View.VISIBLE);
        if (vide) {
            tvVideMessage.setText(R.string.cours_vide_message);
        }
    }

    private void mettreAJourMoyennes() {
        double simple = repository.calculerMoyenneSimple(coursList);
        double ponderee = repository.calculerMoyennePonderee(coursList);
        tvMoyenneSimple.setText(UiFormatUtils.formaterNoteSur20(simple));
        tvMoyennePonderee.setText(UiFormatUtils.formaterNoteSur20(ponderee));
    }

    private void afficherOptionsCours(Cours cours) {
        String[] options = new String[]{
                getString(R.string.action_modifier),
                getString(R.string.action_supprimer)
        };

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.cours_options_titre, cours.getNom()))
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        afficherDialogueModifier(cours);
                    } else if (which == 1) {
                        afficherConfirmationSuppression(cours);
                    }
                })
                .show();
    }

    private void afficherDialogueModifier(Cours cours) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_modifier_cours, null);
        EditText etNom = dialogView.findViewById(R.id.et_modif_nom);
        EditText etCredits = dialogView.findViewById(R.id.et_modif_credits);
        EditText etNote = dialogView.findViewById(R.id.et_modif_note);

        etNom.setText(cours.getNom());
        etCredits.setText(String.valueOf(cours.getCredits()));
        etNote.setText(UiFormatUtils.formaterNombrePourChamp(cours.getNote()));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.cours_dialog_modifier_titre)
                .setView(dialogView)
                .setNegativeButton(R.string.action_annuler, null)
                .setPositiveButton(R.string.action_enregistrer, null)
                .create();

        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nom = String.valueOf(etNom.getText()).trim();
            String creditsTxt = String.valueOf(etCredits.getText()).trim();
            String noteTxt = String.valueOf(etNote.getText()).trim();

            if (nom.isEmpty()) {
                etNom.setError(getString(R.string.ajout_cours_erreur_nom_vide));
                etNom.requestFocus();
                return;
            }

            if (creditsTxt.isEmpty()) {
                etCredits.setError(getString(R.string.ajout_cours_erreur_credits_vide));
                etCredits.requestFocus();
                return;
            }

            int credits;
            try {
                credits = Integer.parseInt(creditsTxt);
                if (credits <= 0) {
                    etCredits.setError(getString(R.string.ajout_cours_erreur_credits_invalide));
                    etCredits.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                etCredits.setError(getString(R.string.ajout_cours_erreur_credits_invalide));
                etCredits.requestFocus();
                return;
            }

            if (noteTxt.isEmpty()) {
                etNote.setError(getString(R.string.ajout_cours_erreur_note_vide));
                etNote.requestFocus();
                return;
            }

            double note;
            try {
                note = UiFormatUtils.parseNote(noteTxt);
                if (note < 0.0 || note > 20.0) {
                    etNote.setError(getString(R.string.ajout_cours_erreur_note_invalide));
                    etNote.requestFocus();
                    return;
                }
            } catch (NumberFormatException e) {
                etNote.setError(getString(R.string.ajout_cours_erreur_note_invalide));
                etNote.requestFocus();
                return;
            }

            Cours modifie = new Cours(cours.getId(), cours.getSemestreId(), nom, credits, note);
            repository.modifierCours(modifie);
            chargerCours(semestreSelectionneId);
            Toast.makeText(this, R.string.cours_modifie_succes, Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        }));

        dialog.show();
    }

    private void afficherConfirmationSuppression(Cours cours) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.cours_supprimer_titre)
                .setMessage(getString(R.string.cours_supprimer_message, cours.getNom()))
                .setNegativeButton(R.string.action_annuler, null)
                .setPositiveButton(R.string.action_supprimer, (dialog, which) -> {
                    repository.supprimerCours(cours.getId());
                    chargerCours(semestreSelectionneId);
                    Toast.makeText(this, R.string.cours_supprime_succes, Toast.LENGTH_SHORT).show();
                })
                .show();
    }
}
