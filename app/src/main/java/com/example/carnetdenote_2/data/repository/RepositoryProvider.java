package com.example.carnetdenote_2.data.repository;

import android.content.Context;

/**
 * Point d'accès unique au repository.
 * Quand le backend réel sera prêt, il suffira de remplacer InMemoryCarnetRepository ici.
 */
public final class RepositoryProvider {

    private static CarnetRepository instance;

    private RepositoryProvider() {
    }

    public static synchronized void init(Context context) {
        if (instance == null) {
            // Plus tard : instance = new BackendCarnetRepository(context.getApplicationContext());
            instance = new InMemoryCarnetRepository();
        }
    }

    public static synchronized CarnetRepository get() {
        if (instance == null) {
            instance = new InMemoryCarnetRepository();
        }
        return instance;
    }

    // Utile pour les tests unitaires / MVVM
    public static synchronized void setRepository(CarnetRepository repository) {
        instance = repository;
    }
}
