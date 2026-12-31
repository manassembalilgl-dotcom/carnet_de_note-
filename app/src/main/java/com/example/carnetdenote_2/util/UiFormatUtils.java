package com.example.carnetdenote_2.util;

import android.graphics.drawable.GradientDrawable;
import android.view.View;

import androidx.annotation.ColorRes;
import androidx.core.content.ContextCompat;

import com.example.carnetdenote_2.R;

import java.util.Locale;

public final class UiFormatUtils {

    private UiFormatUtils() {
    }

    public static String formaterNoteSur20(double valeur) {
        if (Double.isNaN(valeur)) {
            return "-- / 20";
        }
        return String.format(Locale.FRANCE, "%.2f / 20", valeur);
    }

    public static String formaterNombrePourChamp(double valeur) {
        if (valeur == Math.rint(valeur)) {
            return String.format(Locale.ROOT, "%.0f", valeur);
        }
        return String.format(Locale.ROOT, "%.2f", valeur).replaceAll("0+$", "");
    }

    public static double parseNote(String texte) throws NumberFormatException {
        return Double.parseDouble(texte.trim().replace(',', '.'));
    }

    @ColorRes
    public static int getCouleurMention(double moyenne) {
        if (Double.isNaN(moyenne)) {
            return R.color.mention_aucune;
        } else if (moyenne < 10.0) {
            return R.color.mention_ajourne;
        } else if (moyenne < 12.0) {
            return R.color.mention_passable;
        } else if (moyenne < 14.0) {
            return R.color.mention_assez_bien;
        } else if (moyenne < 16.0) {
            return R.color.mention_bien;
        } else {
            return R.color.mention_tres_bien;
        }
    }

    public static void appliquerCouleurBadge(View badge, double moyenne) {
        int couleur = ContextCompat.getColor(badge.getContext(), getCouleurMention(moyenne));
        if (badge.getBackground() instanceof GradientDrawable) {
            GradientDrawable drawable = (GradientDrawable) badge.getBackground().mutate();
            drawable.setColor(couleur);
        } else {
            badge.setBackgroundColor(couleur);
        }
    }
}
