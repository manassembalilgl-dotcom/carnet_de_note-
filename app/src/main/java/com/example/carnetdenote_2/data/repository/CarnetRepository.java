package com.example.carnetdenote_2.data.repository;

import com.example.carnetdenote_2.data.model.Annee;
import com.example.carnetdenote_2.data.model.Cours;
import com.example.carnetdenote_2.data.model.Semestre;

import java.util.List;

/**
 * Contrat entre l'interface (UI / ViewModel) et le backend (données + calculs).
 * Toute moyenne absente (liste vide ou total de crédits égal à 0) retourne Double.NaN.
 */
public interface CarnetRepository {

    // --- Utilisateur ---
    boolean estUtilisateurEnregistre();
    String getNomUtilisateur();
    void enregistrerUtilisateur(String nomComplet);

    // --- Années ---
    List<Annee> getAnnees();
    Annee ajouterAnnee(String libelle);

    // --- Semestres ---
    List<Semestre> getSemestresParAnnee(long anneeId);
    Semestre ajouterSemestre(long anneeId, String libelle);

    // --- Cours ---
    List<Cours> getTousLesCours();
    List<Cours> getCoursParSemestre(long semestreId);
    Cours ajouterCours(long semestreId, String nom, int credits, double note);
    void ajouterCoursEnLot(long semestreId, List<Cours> coursList);
    void modifierCours(Cours cours);
    void supprimerCours(long coursId);

    // --- Calculs & Mentions ---
    double calculerMoyenneSimple(List<Cours> coursList);
    double calculerMoyennePonderee(List<Cours> coursList);
    double calculerMoyennePondereeGlobale();
    String getMention(double moyenne);
}
