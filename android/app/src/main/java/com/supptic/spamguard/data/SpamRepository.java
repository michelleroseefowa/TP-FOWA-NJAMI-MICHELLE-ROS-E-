package com.supptic.spamguard.data;

import android.util.Log;
import com.google.gson.JsonParser;

import com.supptic.spamguard.model.AnalysisRequest;
import com.supptic.spamguard.model.AnalysisResponse;
import com.supptic.spamguard.model.EtatServeur;
import com.supptic.spamguard.model.ModelMetrics;
import com.supptic.spamguard.network.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public final class SpamRepository {
    public interface RepositoryCallback<T> {
        void onSuccess(T data);
        void onError(String message);
    }

    public void analyze(String text, RepositoryCallback<AnalysisResponse> callback) {
        RetrofitClient.getApi().analyze(new AnalysisRequest(text)).enqueue(new Callback<AnalysisResponse>() {
            @Override
            public void onResponse(Call<AnalysisResponse> call, Response<AnalysisResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("HTTP " + response.code() + " : " + messageErreur(response));
                }
            }

            @Override
            public void onFailure(Call<AnalysisResponse> call, Throwable throwable) {
                String message = throwable.getClass().getSimpleName() + " : " + throwable.getMessage();
                Log.e("SpamGuard", "Erreur lors de l'analyse : " + message, throwable);
                callback.onError(message);
            }
        });
    }

    public void verifierServeur(RepositoryCallback<EtatServeur> callback) {
        RetrofitClient.getApi().getHealth().enqueue(new Callback<EtatServeur>() {
            @Override
            public void onResponse(Call<EtatServeur> call, Response<EtatServeur> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("HTTP " + response.code());
                }
            }

            @Override
            public void onFailure(Call<EtatServeur> call, Throwable throwable) {
                String message = throwable.getClass().getSimpleName() + " : " + throwable.getMessage();
                Log.e("SpamGuard", "Impossible de joindre /api/sante : " + message, throwable);
                callback.onError(message);
            }
        });
    }

    public void getMetrics(RepositoryCallback<ModelMetrics> callback) {
        RetrofitClient.getApi().getMetrics().enqueue(new Callback<ModelMetrics>() {
            @Override
            public void onResponse(Call<ModelMetrics> call, Response<ModelMetrics> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("HTTP " + response.code() + " : " + messageErreur(response));
                }
            }

            @Override
            public void onFailure(Call<ModelMetrics> call, Throwable throwable) {
                String message = throwable.getClass().getSimpleName() + " : " + throwable.getMessage();
                Log.e("SpamGuard", "Impossible de joindre /api/modele : " + message, throwable);
                callback.onError(message);
            }
        });
    }

    private String messageErreur(Response<?> response) {
        try {
            String corps = response.errorBody() != null ? response.errorBody().string() : "";
            return JsonParser.parseString(corps).getAsJsonObject().get("message").getAsString();
        } catch (Exception exception) {
            return "Réponse HTTP " + response.code();
        }
    }
}
