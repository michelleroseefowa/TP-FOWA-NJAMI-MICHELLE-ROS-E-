package com.supptic.spamguard.data;

public final class HistoriqueAnalyse {
    private final String texte;
    private final boolean spam;
    private final double probabiliteSpam;
    private final long dateEpochMillis;

    public HistoriqueAnalyse(
            String texte,
            boolean spam,
            double probabiliteSpam,
            long dateEpochMillis
    ) {
        this.texte = texte;
        this.spam = spam;
        this.probabiliteSpam = probabiliteSpam;
        this.dateEpochMillis = dateEpochMillis;
    }

    public String getTexte() {
        return texte;
    }

    public boolean isSpam() {
        return spam;
    }

    public double getProbabiliteSpam() {
        return probabiliteSpam;
    }

    public long getDateEpochMillis() {
        return dateEpochMillis;
    }
}
