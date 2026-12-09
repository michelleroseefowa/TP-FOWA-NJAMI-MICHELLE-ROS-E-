package com.supptic.spamguard.data;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class HistoriqueStore {
    private static final String PREFERENCES = "spamguard_historique";
    private static final String KEY_ANALYSES = "analyses";
    private static final int MAX_ANALYSES = 50;

    private HistoriqueStore() {
    }

    public static List<HistoriqueAnalyse> charger(Context context) {
        SharedPreferences preferences = context.getSharedPreferences(
                PREFERENCES,
                Context.MODE_PRIVATE
        );
        String contenu = preferences.getString(KEY_ANALYSES, "[]");

        try {
            JSONArray analyses = new JSONArray(contenu);
            List<HistoriqueAnalyse> historique = new ArrayList<>(analyses.length());
            for (int i = 0; i < analyses.length(); i++) {
                JSONObject analyse = analyses.getJSONObject(i);
                historique.add(new HistoriqueAnalyse(
                        analyse.getString("texte"),
                        analyse.getBoolean("spam"),
                        analyse.getDouble("probabilite_spam"),
                        analyse.getLong("date_epoch_millis")
                ));
            }
            return historique;
        } catch (JSONException exception) {
            throw new IllegalStateException("L’historique local est illisible.", exception);
        }
    }

    public static void ajouter(
            Context context,
            String texte,
            boolean spam,
            double probabiliteSpam
    ) {
        if (texte == null || texte.trim().isEmpty() || texte.length() > 1000) {
            throw new IllegalArgumentException("Le texte doit contenir entre 1 et 1000 caractères.");
        }
        if (!Double.isFinite(probabiliteSpam) || probabiliteSpam < 0 || probabiliteSpam > 1) {
            throw new IllegalArgumentException("La probabilité doit être comprise entre 0 et 1.");
        }

        List<HistoriqueAnalyse> analyses = new ArrayList<>(charger(context));
        analyses.add(new HistoriqueAnalyse(
                texte.trim(),
                spam,
                probabiliteSpam,
                System.currentTimeMillis()
        ));
        if (analyses.size() > MAX_ANALYSES) {
            analyses.remove(0);
        }
        sauvegarder(context, analyses);
    }

    public static void effacer(Context context) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_ANALYSES)
                .apply();
    }

    private static void sauvegarder(Context context, List<HistoriqueAnalyse> analyses) {
        JSONArray json = new JSONArray();
        try {
            for (HistoriqueAnalyse analyse : analyses) {
                JSONObject objet = new JSONObject();
                objet.put("texte", analyse.getTexte());
                objet.put("spam", analyse.isSpam());
                objet.put("probabilite_spam", analyse.getProbabiliteSpam());
                objet.put("date_epoch_millis", analyse.getDateEpochMillis());
                json.put(objet);
            }
        } catch (JSONException exception) {
            throw new IllegalStateException("Impossible d’enregistrer l’historique.", exception);
        }

        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_ANALYSES, json.toString())
                .apply();
    }
}
