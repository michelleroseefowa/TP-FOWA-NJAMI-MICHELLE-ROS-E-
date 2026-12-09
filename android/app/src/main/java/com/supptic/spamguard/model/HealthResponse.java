package com.supptic.spamguard.model;

import com.google.gson.annotations.SerializedName;

public final class HealthResponse {
    @SerializedName("statut")
    private String statut;

    public String getStatut() {
        return statut;
    }
}
