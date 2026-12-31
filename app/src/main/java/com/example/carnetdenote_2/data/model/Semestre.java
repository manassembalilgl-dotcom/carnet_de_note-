package com.example.carnetdenote_2.data.model;

import androidx.annotation.NonNull;

import java.util.Objects;

public class Semestre {
    private final long id;
    private final long anneeId;
    private final String libelle;

    public Semestre(long id, long anneeId, String libelle) {
        this.id = id;
        this.anneeId = anneeId;
        this.libelle = libelle;
    }

    public long getId() {
        return id;
    }

    public long getAnneeId() {
        return anneeId;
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
        if (!(o instanceof Semestre)) return false;
        Semestre semestre = (Semestre) o;
        return id == semestre.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
