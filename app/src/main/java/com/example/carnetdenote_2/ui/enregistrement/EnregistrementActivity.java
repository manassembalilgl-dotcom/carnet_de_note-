package com.example.carnetdenote_2.ui.enregistrement;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.carnetdenote_2.R;
import com.example.carnetdenote_2.data.repository.CarnetRepository;
import com.example.carnetdenote_2.data.repository.RepositoryProvider;
import com.example.carnetdenote_2.ui.accueil.AccueilActivity;
import com.example.carnetdenote_2.util.EdgeToEdgeUtils;
import com.google.android.material.button.MaterialButton;

public class EnregistrementActivity extends AppCompatActivity {

    private CarnetRepository repository;
    private EditText etNomComplet;
    private MaterialButton btnCommencer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        RepositoryProvider.init(this);
        repository = RepositoryProvider.get();

        // Affiché uniquement au premier lancement
        if (repository.estUtilisateurEnregistre()) {
            allerVersAccueil();
            return;
        }

        setContentView(R.layout.activity_enregistrement);
        EdgeToEdgeUtils.activer(this, R.id.main);

        initVues();
        initEvenements();
    }

    private void initVues() {
        etNomComplet = findViewById(R.id.et_nom_complet);
        btnCommencer = findViewById(R.id.btn_commencer);
    }

    private void initEvenements() {
        btnCommencer.setOnClickListener(v -> validerEtEnregistrer());

        etNomComplet.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                validerEtEnregistrer();
                return true;
            }
            return false;
        });

        etNomComplet.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                etNomComplet.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void validerEtEnregistrer() {
        String nom = String.valueOf(etNomComplet.getText()).trim();

        if (nom.isEmpty()) {
            etNomComplet.setError(getString(R.string.enregistrement_erreur_nom_vide));
            etNomComplet.requestFocus();
            return;
        }

        if (nom.length() < 2) {
            etNomComplet.setError(getString(R.string.enregistrement_erreur_nom_court));
            etNomComplet.requestFocus();
            return;
        }

        repository.enregistrerUtilisateur(nom);
        allerVersAccueil();
    }

    private void allerVersAccueil() {
        Intent intent = new Intent(this, AccueilActivity.class);
        startActivity(intent);
        finish();
    }
}
