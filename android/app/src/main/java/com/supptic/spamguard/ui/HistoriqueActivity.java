package com.supptic.spamguard.ui;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.supptic.spamguard.R;
import com.supptic.spamguard.data.HistoriqueAnalyse;
import com.supptic.spamguard.data.HistoriqueStore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class HistoriqueActivity extends AppCompatActivity {
    private AnalyseAdapter adapter;
    private RecyclerView recyclerHistorique;
    private View layoutVide;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historique);

        toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationIcon(androidx.appcompat.R.drawable.abc_ic_ab_back_material);
        toolbar.setNavigationOnClickListener(view -> finish());
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_vider) {
                confirmerEffacement();
                return true;
            }
            return false;
        });

        recyclerHistorique = findViewById(R.id.recyclerHistorique);
        layoutVide = findViewById(R.id.layoutVide);
        recyclerHistorique.setLayoutManager(new LinearLayoutManager(this));
        adapter = new AnalyseAdapter();
        recyclerHistorique.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        actualiserHistorique();
    }

    private void actualiserHistorique() {
        List<HistoriqueAnalyse> analyses = new ArrayList<>(HistoriqueStore.charger(this));
        Collections.reverse(analyses);
        boolean vide = analyses.isEmpty();
        adapter.submitList(analyses);
        layoutVide.setVisibility(vide ? View.VISIBLE : View.GONE);
        recyclerHistorique.setVisibility(vide ? View.GONE : View.VISIBLE);
        toolbar.getMenu().findItem(R.id.action_vider).setVisible(!vide);
    }

    private void confirmerEffacement() {
        new MaterialAlertDialogBuilder(this)
                .setMessage(R.string.clear_history_confirmation)
                .setNegativeButton(R.string.cancel, (dialog, which) -> dialog.dismiss())
                .setPositiveButton(R.string.clear, (dialog, which) -> {
                    HistoriqueStore.effacer(this);
                    actualiserHistorique();
                })
                .show();
    }
}
