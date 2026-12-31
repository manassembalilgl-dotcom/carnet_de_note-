package com.example.carnetdenote_2.data.repository;

import com.example.carnetdenote_2.data.model.Annee;
import com.example.carnetdenote_2.data.model.Cours;
import com.example.carnetdenote_2.data.model.Semestre;

import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation temporaire en mémoire avec données fictives.
 * À remplacer par l'implémentation réelle (Room / SQLite / SharedPreferences) du collègue.
 */
public class InMemoryCarnetRepository implements CarnetRepository {

    private String nomUtilisateur = null; // null => affiche l'écran d'enregistrement au 1er lancement

    private long nextAnneeId = 1;
    private long nextSemestreId = 1;
    private long nextCoursId = 1;

    private final List<Annee> annees = new ArrayList<>();
    private final List<Semestre> semestres = new ArrayList<>();
    private final List<Cours> cours = new ArrayList<>();

    public InMemoryCarnetRepository() {
        chargerDonneesFictives();
    }

    private void chargerDonneesFictives() {
        Annee a1 = ajouterAnnee("2024 - 2025");
        Annee a2 = ajouterAnnee("2025 - 2026");

        Semestre s1 = ajouterSemestre(a1.getId(), "Semestre 1");
        Semestre s2 = ajouterSemestre(a1.getId(), "Semestre 2");
        Semestre s3 = ajouterSemestre(a2.getId(), "Semestre 1");

        ajouterCours(s1.getId(), "Algorithmique", 5, 15.5);
        ajouterCours(s1.getId(), "Mathématiques discrètes", 4, 12.0);
        ajouterCours(s1.getId(), "Anglais technique", 2, 16.5);

        ajouterCours(s2.getId(), "Bases de données", 5, 14.0);
        ajouterCours(s2.getId(), "Réseaux informatiques", 4, 9.5);

        ajouterCours(s3.getId(), "Développement Android", 6, 17.0);
        ajouterCours(s3.getId(), "Génie logiciel", 4, 11.5);
    }

    // --- Utilisateur ---

    @Override
    public boolean estUtilisateurEnregistre() {
        return nomUtilisateur != null && !nomUtilisateur.trim().isEmpty();
    }

    @Override
    public String getNomUtilisateur() {
        return nomUtilisateur != null ? nomUtilisateur : "";
    }

    @Override
    public void enregistrerUtilisateur(String nomComplet) {
        this.nomUtilisateur = nomComplet != null ? nomComplet.trim() : "";
    }

    // --- Années ---

    @Override
    public List<Annee> getAnnees() {
        return new ArrayList<>(annees);
    }

    @Override
    public Annee ajouterAnnee(String libelle) {
        Annee annee = new Annee(nextAnneeId++, libelle.trim());
        annees.add(annee);
        return annee;
    }

    // --- Semestres ---

    @Override
    public List<Semestre> getSemestresParAnnee(long anneeId) {
        List<Semestre> result = new ArrayList<>();
        for (Semestre s : semestres) {
            if (s.getAnneeId() == anneeId) {
                result.add(s);
            }
        }
        return result;
    }

    @Override
    public Semestre ajouterSemestre(long anneeId, String libelle) {
        Semestre semestre = new Semestre(nextSemestreId++, anneeId, libelle.trim());
        semestres.add(semestre);
        return semestre;
    }

    // --- Cours ---

    @Override
    public List<Cours> getTousLesCours() {
        return new ArrayList<>(cours);
    }

    @Override
    public List<Cours> getCoursParSemestre(long semestreId) {
        List<Cours> result = new ArrayList<>();
        for (Cours c : cours) {
            if (c.getSemestreId() == semestreId) {
                result.add(c);
            }
        }
        return result;
    }

    @Override
    public Cours ajouterCours(long semestreId, String nom, int credits, double note) {
        Cours nouveau = new Cours(nextCoursId++, semestreId, nom.trim(), credits, note);
        cours.add(nouveau);
        return nouveau;
    }

    @Override
    public void ajouterCoursEnLot(long semestreId, List<Cours> coursList) {
        if (coursList == null) return;
        for (Cours c : coursList) {
            ajouterCours(semestreId, c.getNom(), c.getCredits(), c.getNote());
        }
    }

    @Override
    public void modifierCours(Cours coursModifie) {
        for (int i = 0; i < cours.size(); i++) {
            if (cours.get(i).getId() == coursModifie.getId()) {
                cours.set(i, coursModifie);
                return;
            }
        }
    }

    @Override
    public void supprimerCours(long coursId) {
        for (int i = 0; i < cours.size(); i++) {
            if (cours.get(i).getId() == coursId) {
                cours.remove(i);
                return;
            }
        }
    }

    // --- Calculs & Mentions ---

    @Override
    public double calculerMoyenneSimple(List<Cours> coursList) {
        if (coursList == null || coursList.isEmpty()) {
            return Double.NaN;
        }
        double somme = 0.0;
        for (Cours c : coursList) {
            somme += c.getNote();
        }
        return somme / coursList.size();
    }

    @Override
    public double calculerMoyennePonderee(List<Cours> coursList) {
        if (coursList == null || coursList.isEmpty()) {
            return Double.NaN;
        }
        double sommeNotes = 0.0;
        int totalCredits = 0;
        for (Cours c : coursList) {
            sommeNotes += c.getNote() * c.getCredits();
            totalCredits += c.getCredits();
        }
        if (totalCredits == 0) {
            return Double.NaN;
        }
        return sommeNotes / totalCredits;
    }

    @Override
    public double calculerMoyennePondereeGlobale() {
        return calculerMoyennePonderee(cours);
    }

    @Override
    public String getMention(double moyenne) {
        if (Double.isNaN(moyenne)) {
            return "Aucune note";
        } else if (moyenne < 10.0) {
            return "Ajourné";
        } else if (moyenne < 12.0) {
            return "Passable";
        } else if (moyenne < 14.0) {
            return "Assez bien";
        } else if (moyenne < 16.0) {
            return "Bien";
        } else {
            return "Très bien";
        }
    }
}
