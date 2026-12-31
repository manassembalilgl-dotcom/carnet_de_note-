package com.example.carnetdenote_2.ui.accueil;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.carnetdenote_2.R;
import com.example.carnetdenote_2.data.repository.CarnetRepository;
import com.example.carnetdenote_2.data.repository.RepositoryProvider;
import com.example.carnetdenote_2.ui.annee.AnneesActivity;
import com.example.carnetdenote_2.ui.cours.CoursActivity;
import com.example.carnetdenote_2.ui.semestre.SemestresActivity;
import com.example.carnetdenote_2.util.EdgeToEdgeUtils;
import com.example.carnetdenote_2.util.UiFormatUtils;

public class AccueilActivity extends AppCompatActivity {

    private CarnetRepository repository;

    private TextView tvBienvenue;
    private TextView tvMoyenneGenerale;
    private TextView tvMentionGenerale;
    private TextView tvCountAnnees;
    private TextView tvCountCours;

    private LinearLayout cardAnnees;
    private LinearLayout cardSemestres;
    private LinearLayout cardCours;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accueil);
        EdgeToEdgeUtils.activer(this, R.id.main);

        RepositoryProvider.init(this);
        repository = RepositoryProvider.get();

        initVues();
        initEvenements();
    }

    @Override
    protected void onResume() {
        super.onResume();
        rafraichirDonnees();
    }

    private void initVues() {
        tvBienvenue = findViewById(R.id.tv_bienvenue);
        tvMoyenneGenerale = findViewById(R.id.tv_moyenne_generale);
        tvMentionGenerale = findViewById(R.id.tv_mention_generale);
        tvCountAnnees = findViewById(R.id.tv_count_annees);
        tvCountCours = findViewById(R.id.tv_count_cours);

        cardAnnees = findViewById(R.id.card_annees);
        cardSemestres = findViewById(R.id.card_semestres);
        cardCours = findViewById(R.id.card_cours);
    }

    private void initEvenements() {
        cardAnnees.setOnClickListener(v ->
                startActivity(new Intent(this, AnneesActivity.class))
        );

        cardSemestres.setOnClickListener(v ->
                startActivity(new Intent(this, SemestresActivity.class))
        );

        cardCours.setOnClickListener(v ->
                startActivity(new Intent(this, CoursActivity.class))
        );
    }

    private void rafraichirDonnees() {
        String nom = repository.getNomUtilisateur();
        tvBienvenue.setText(getString(R.string.accueil_salutation, nom));

        double moyenneGlobale = repository.calculerMoyennePondereeGlobale();
        tvMoyenneGenerale.setText(UiFormatUtils.formaterNoteSur20(moyenneGlobale));
        tvMentionGenerale.setText(repository.getMention(moyenneGlobale));

        int nbAnnees = repository.getAnnees().size();
        tvCountAnnees.setText(getResources().getQuantityString(
                R.plurals.accueil_compteur_annees, nbAnnees, nbAnnees
        ));

        int nbCours = repository.getTousLesCours().size();
        tvCountCours.setText(getResources().getQuantityString(
                R.plurals.accueil_compteur_cours, nbCours, nbCours
        ));
    }
}
