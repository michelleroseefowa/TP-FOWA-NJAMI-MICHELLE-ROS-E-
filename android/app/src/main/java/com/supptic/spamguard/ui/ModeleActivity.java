package com.supptic.spamguard.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;
import com.supptic.spamguard.R;
import com.supptic.spamguard.model.ModelMetrics;
import com.supptic.spamguard.viewmodel.SpamViewModel;
import com.supptic.spamguard.viewmodel.UiState;

public final class ModeleActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modele);

        MaterialToolbar toolbar = findViewById(R.id.modelToolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(view -> finish());

        ProgressBar progress = findViewById(R.id.modelProgress);
        View content = findViewById(R.id.modelContent);
        SpamViewModel viewModel = new ViewModelProvider(this).get(SpamViewModel.class);
        viewModel.getMetricsState().observe(this, state -> {
            progress.setVisibility(state.getStatus() == UiState.Status.LOADING ? View.VISIBLE : View.GONE);
            if (state.getStatus() == UiState.Status.ERROR) {
                content.setVisibility(View.GONE);
                Snackbar.make(findViewById(android.R.id.content), state.getMessage(), Snackbar.LENGTH_LONG).show();
            } else if (state.getStatus() == UiState.Status.SUCCESS) {
                content.setVisibility(View.VISIBLE);
                afficherMetriques(state.getData());
            }
        });
        viewModel.loadMetrics();
    }

    private void afficherMetriques(ModelMetrics metrics) {
        setPourcentage(R.id.metriqueExactitude, R.string.metrique_exactitude, metrics.getExactitude());
        setPourcentage(R.id.metriquePrecision, R.string.metrique_precision, metrics.getPrecisionSpam());
        setPourcentage(R.id.metriqueRappel, R.string.metrique_rappel, metrics.getRappelSpam());
        setPourcentage(R.id.metriqueF1, R.string.metrique_f1, metrics.getF1Spam());
        ((TextView) findViewById(R.id.nombreEntrainement)).setText(
                getString(R.string.nb_entrainement_format, metrics.getNombreEntrainement()));
        ((TextView) findViewById(R.id.nombreTest)).setText(
                getString(R.string.nb_test_format, metrics.getNombreTest()));
        ((TextView) findViewById(R.id.dateEntrainement)).setText(
                getString(R.string.date_format, metrics.getDateEntrainement()));
    }

    private void setPourcentage(int viewId, int labelId, double value) {
        ((TextView) findViewById(viewId)).setText(
                getString(labelId) + " : " + String.format(java.util.Locale.getDefault(), "%.2f %%", value * 100));
    }
}
