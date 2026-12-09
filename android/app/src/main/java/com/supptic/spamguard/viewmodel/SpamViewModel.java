package com.supptic.spamguard.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.supptic.spamguard.data.SpamRepository;
import com.supptic.spamguard.model.AnalysisResponse;
import com.supptic.spamguard.model.ModelMetrics;
import com.supptic.spamguard.model.EtatServeur;

public final class SpamViewModel extends ViewModel {
    private final SpamRepository repository = new SpamRepository();
    private final MutableLiveData<UiState<AnalysisResponse>> analysisState = new MutableLiveData<>();
    private final MutableLiveData<UiState<ModelMetrics>> metricsState = new MutableLiveData<>();
    private final MutableLiveData<UiState<EtatServeur>> serverState = new MutableLiveData<>();
    private final MutableLiveData<Long> analysisDuration = new MutableLiveData<>();

    public LiveData<UiState<AnalysisResponse>> getAnalysisState() {
        return analysisState;
    }

    public LiveData<UiState<ModelMetrics>> getMetricsState() {
        return metricsState;
    }

    public LiveData<UiState<EtatServeur>> getServerState() {
        return serverState;
    }

    public LiveData<Long> getAnalysisDuration() {
        return analysisDuration;
    }

    public void analyze(String text) {
        String trimmed = text == null ? "" : text.trim();
        if (trimmed.isEmpty()) {
            analysisState.setValue(UiState.error("Le texte ne doit pas être vide."));
            return;
        }
        if (trimmed.length() > 1000) {
            analysisState.setValue(UiState.error("Le texte doit contenir au maximum 1 000 caractères."));
            return;
        }

        analysisState.setValue(UiState.loading());
        long startedAt = System.nanoTime();
        repository.analyze(trimmed, new SpamRepository.RepositoryCallback<AnalysisResponse>() {
            @Override
            public void onSuccess(AnalysisResponse data) {
                analysisState.setValue(UiState.success(data));
                analysisDuration.setValue((System.nanoTime() - startedAt) / 1_000_000L);
            }

            @Override
            public void onError(String message) {
                analysisState.setValue(UiState.error(message));
                analysisDuration.setValue((System.nanoTime() - startedAt) / 1_000_000L);
            }
        });
    }

    public void verifierServeur() {
        serverState.setValue(UiState.loading());
        repository.verifierServeur(new SpamRepository.RepositoryCallback<EtatServeur>() {
            @Override
            public void onSuccess(EtatServeur data) {
                serverState.setValue(UiState.success(data));
            }

            @Override
            public void onError(String message) {
                serverState.setValue(UiState.error(message));
            }
        });
    }

    public void loadMetrics() {
        metricsState.setValue(UiState.loading());
        repository.getMetrics(new SpamRepository.RepositoryCallback<ModelMetrics>() {
            @Override
            public void onSuccess(ModelMetrics data) {
                metricsState.setValue(UiState.success(data));
            }

            @Override
            public void onError(String message) {
                metricsState.setValue(UiState.error(message));
            }
        });
    }
}
