package com.example.carnetdenote_2.data.model;

import androidx.annotation.NonNull;

import java.util.Objects;

public class Annee {
    private final long id;
    private final String libelle;

    public Annee(long id, String libelle) {
        this.id = id;
        this.libelle = libelle;
    }

    public long getId() {
        return id;
    }

    public String getLibelle() {
        return libelle;
    }

    @NonNull
    @Override
    public String toString() {
        return libelle;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Annee)) return false;
        Annee annee = (Annee) o;
        return id == annee.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
