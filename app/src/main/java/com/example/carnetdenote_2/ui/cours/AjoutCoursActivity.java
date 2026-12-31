package com.example.carnetdenote_2.ui.cours;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.carnetdenote_2.R;
import com.example.carnetdenote_2.data.model.Annee;
import com.example.carnetdenote_2.data.model.Cours;
import com.example.carnetdenote_2.data.model.Semestre;
import com.example.carnetdenote_2.data.repository.CarnetRepository;
import com.example.carnetdenote_2.data.repository.RepositoryProvider;
import com.example.carnetdenote_2.util.EdgeToEdgeUtils;
import com.example.carnetdenote_2.util.UiFormatUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class AjoutCoursActivity extends AppCompatActivity {

    public static final String EXTRA_ANNEE_ID = "extra_annee_id";
    public static final String EXTRA_SEMESTRE_ID = "extra_semestre_id";

    private CarnetRepository repository;

    private final List<Annee> annees = new ArrayList<>();
    private final List<Semestre> semestres = new ArrayList<>();
    private ArrayAdapter<Annee> anneeAdapter;
    private ArrayAdapter<Semestre> semestreAdapter;

    private long anneeInitialeId = -1L;
    private long anneeSelectionneeId = -1L;
    private long semestreSelectionneId = -1L;

    private ImageButton btnRetour;
    private ScrollView scrollView;
    private Spinner spAnnee;
    private Spinner spSemestre;
    private TextView tvAlerteHierarchie;
    private LinearLayout llLignesCours;
    private MaterialButton btnAjouterLigne;
    private MaterialButton btnEnregistrer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajout_cours);
        EdgeToEdgeUtils.activer(this, R.id.main);

        RepositoryProvider.init(this);
        repository = RepositoryProvider.get();

        if (getIntent() != null) {
            anneeInitialeId = getIntent().getLongExtra(EXTRA_ANNEE_ID, -1L);
            anneeSelectionneeId = anneeInitialeId;
            semestreSelectionneId = getIntent().getLongExtra(EXTRA_SEMESTRE_ID, -1L);
        }

        initVues();
        initEvenements();
        chargerAnnees();
        ajouterLigneCours(false); // Première ligne par défaut
    }

    private void initVues() {
        btnRetour = findViewById(R.id.btn_retour);
        scrollView = findViewById(R.id.scroll_ajout_cours);
        spAnnee = findViewById(R.id.sp_ajout_annee);
        spSemestre = findViewById(R.id.sp_ajout_semestre);
        tvAlerteHierarchie = findViewById(R.id.tv_ajout_alerte_hierarchie);
        llLignesCours = findViewById(R.id.ll_lignes_cours);
        btnAjouterLigne = findViewById(R.id.btn_ajouter_ligne);
        btnEnregistrer = findViewById(R.id.btn_enregistrer_cours);

        anneeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, annees);
        anneeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spAnnee.setAdapter(anneeAdapter);

        semestreAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, semestres);
        semestreAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spSemestre.setAdapter(semestreAdapter);
    }

    private void initEvenements() {
        btnRetour.setOnClickListener(v -> finish());
        btnAjouterLigne.setOnClickListener(v -> ajouterLigneCours(true));
        btnEnregistrer.setOnClickListener(v -> validerEtEnregistrer());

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
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void chargerAnnees() {
        annees.clear();
        annees.addAll(repository.getAnnees());
        anneeAdapter.notifyDataSetChanged();

        if (annees.isEmpty()) {
            tvAlerteHierarchie.setText(R.string.ajout_cours_erreur_annee);
            tvAlerteHierarchie.setVisibility(View.VISIBLE);
            btnEnregistrer.setEnabled(false);
            spSemestre.setEnabled(false);
            return;
        }

        int indexAnnee = 0;
        for (int i = 0; i < annees.size(); i++) {
            if (annees.get(i).getId() == anneeInitialeId) {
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
            tvAlerteHierarchie.setText(R.string.ajout_cours_erreur_semestre);
            tvAlerteHierarchie.setVisibility(View.VISIBLE);
            btnEnregistrer.setEnabled(false);
            spSemestre.setEnabled(false);
            return;
        }

        tvAlerteHierarchie.setVisibility(View.GONE);
        btnEnregistrer.setEnabled(true);
        spSemestre.setEnabled(true);

        int indexSemestre = 0;
        for (int i = 0; i < semestres.size(); i++) {
            if (semestres.get(i).getId() == semestreSelectionneId) {
                indexSemestre = i;
                break;
            }
        }
        spSemestre.setSelection(indexSemestre);
        semestreSelectionneId = semestres.get(indexSemestre).getId();
    }

    private void ajouterLigneCours(boolean scrollerEnBas) {
        View ligne = LayoutInflater.from(this).inflate(R.layout.item_ligne_cours, llLignesCours, false);
        TextView btnRetirer = ligne.findViewById(R.id.btn_retirer_ligne);

        btnRetirer.setOnClickListener(v -> {
            llLignesCours.removeView(ligne);
            actualiserNumerotationLignes();
        });

        llLignesCours.addView(ligne);
        actualiserNumerotationLignes();

        if (scrollerEnBas) {
            scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
        }
    }

    private void actualiserNumerotationLignes() {
        int count = llLignesCours.getChildCount();
        for (int i = 0; i < count; i++) {
            View ligne = llLignesCours.getChildAt(i);
            TextView tvNumero = ligne.findViewById(R.id.tv_ligne_numero);
            TextView btnRetirer = ligne.findViewById(R.id.btn_retirer_ligne);

            tvNumero.setText(getString(R.string.ajout_cours_ligne_titre, i + 1));
            btnRetirer.setVisibility(count > 1 ? View.VISIBLE : View.GONE);
        }
    }

    private void validerEtEnregistrer() {
        if (annees.isEmpty()) {
            Toast.makeText(this, R.string.ajout_cours_erreur_annee, Toast.LENGTH_SHORT).show();
            return;
        }
        if (semestres.isEmpty() || semestreSelectionneId == -1L) {
            Toast.makeText(this, R.string.ajout_cours_erreur_semestre, Toast.LENGTH_SHORT).show();
            return;
        }

        List<Cours> coursAEnregistrer = new ArrayList<>();
        boolean toutValide = true;
        View premierChampInvalide = null;

        int count = llLignesCours.getChildCount();
        for (int i = 0; i < count; i++) {
            View ligne = llLignesCours.getChildAt(i);
            EditText etNom = ligne.findViewById(R.id.et_ligne_nom);
            EditText etCredits = ligne.findViewById(R.id.et_ligne_credits);
            EditText etNote = ligne.findViewById(R.id.et_ligne_note);

            etNom.setError(null);
            etCredits.setError(null);
            etNote.setError(null);

            String nom = String.valueOf(etNom.getText()).trim();
            String creditsTxt = String.valueOf(etCredits.getText()).trim();
            String noteTxt = String.valueOf(etNote.getText()).trim();

            boolean ligneValide = true;

            if (nom.isEmpty()) {
                etNom.setError(getString(R.string.ajout_cours_erreur_nom_vide));
                ligneValide = false;
                if (premierChampInvalide == null) premierChampInvalide = etNom;
            }

            int credits = 0;
            if (creditsTxt.isEmpty()) {
                etCredits.setError(getString(R.string.ajout_cours_erreur_credits_vide));
                ligneValide = false;
                if (premierChampInvalide == null) premierChampInvalide = etCredits;
            } else {
                try {
                    credits = Integer.parseInt(creditsTxt);
                    if (credits <= 0) {
                        etCredits.setError(getString(R.string.ajout_cours_erreur_credits_invalide));
                        ligneValide = false;
                        if (premierChampInvalide == null) premierChampInvalide = etCredits;
                    }
                } catch (NumberFormatException e) {
                    etCredits.setError(getString(R.string.ajout_cours_erreur_credits_invalide));
                    ligneValide = false;
                    if (premierChampInvalide == null) premierChampInvalide = etCredits;
                }
            }

            double note = 0.0;
            if (noteTxt.isEmpty()) {
                etNote.setError(getString(R.string.ajout_cours_erreur_note_vide));
                ligneValide = false;
                if (premierChampInvalide == null) premierChampInvalide = etNote;
            } else {
                try {
                    note = UiFormatUtils.parseNote(noteTxt);
                    if (note < 0.0 || note > 20.0) {
                        etNote.setError(getString(R.string.ajout_cours_erreur_note_invalide));
                        ligneValide = false;
                        if (premierChampInvalide == null) premierChampInvalide = etNote;
                    }
                } catch (NumberFormatException e) {
                    etNote.setError(getString(R.string.ajout_cours_erreur_note_invalide));
                    ligneValide = false;
                    if (premierChampInvalide == null) premierChampInvalide = etNote;
                }
            }

            if (ligneValide) {
                coursAEnregistrer.add(new Cours(0, semestreSelectionneId, nom, credits, note));
            } else {
                toutValide = false;
            }
        }

        if (!toutValide) {
            if (premierChampInvalide != null) {
                premierChampInvalide.requestFocus();
            }
            return;
        }

        repository.ajouterCoursEnLot(semestreSelectionneId, coursAEnregistrer);
        int nb = coursAEnregistrer.size();
        Toast.makeText(
                this,
                getResources().getQuantityString(R.plurals.ajout_cours_succes, nb, nb),
                Toast.LENGTH_SHORT
        ).show();
        finish();
    }
}
