package com.example.carnetdenote_2.data.model;

import java.util.Objects;

public class Cours {
    private final long id;
    private final long semestreId;
    private final String nom;
    private final int credits;
    private final double note;

    public Cours(long id, long semestreId, String nom, int credits, double note) {
        this.id = id;
        this.semestreId = semestreId;
        this.nom = nom;
        this.credits = credits;
        this.note = note;
    }

    public long getId() {
        return id;
    }

    public long getSemestreId() {
        return semestreId;
    }

    public String getNom() {
        return nom;
    }

    public int getCredits() {
        return credits;
    }

    public double getNote() {
        return note;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cours)) return false;
        Cours cours = (Cours) o;
        return id == cours.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
