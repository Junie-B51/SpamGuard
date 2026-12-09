package com.supptic.spamguard.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.supptic.spamguard.R;
import com.supptic.spamguard.databinding.ActivityMainBinding;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private AnalyseViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        viewModel = new ViewModelProvider(this).get(AnalyseViewModel.class);

        configurerBoutons();
        observerViewModel();
    }

    @Override
    protected void onResume() {
        super.onResume();
        viewModel.verifierServeur();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_historique) {
            startActivity(new Intent(this, HistoriqueActivity.class));
            return true;
        } else if (id == R.id.action_modele) {
            startActivity(new Intent(this, ModeleActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void configurerBoutons() {
        binding.btnHistorique.setOnClickListener(v ->
                startActivity(new Intent(this, HistoriqueActivity.class)));
        binding.btnColler.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null && clipboard.hasPrimaryClip() && clipboard.getPrimaryClip() != null && clipboard.getPrimaryClip().getItemCount() > 0) {
                ClipData.Item item = clipboard.getPrimaryClip().getItemAt(0);
                CharSequence text = item != null ? item.coerceToText(this) : null;
                if (text != null && text.length() > 0) {
                    binding.etMessage.setText(text);
                    binding.tilMessage.setError(null);
                } else {
                    Toast.makeText(this, R.string.presse_papiers_vide, Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, R.string.presse_papiers_vide, Toast.LENGTH_SHORT).show();
            }
        });

        binding.chipServeur.setOnClickListener(v -> viewModel.verifierServeur());

        binding.chipArnaque.setOnClickListener(v -> {
            binding.etMessage.setText(R.string.texte_exemple_arnaque);
            binding.tilMessage.setError(null);
        });
        binding.chipNormal.setOnClickListener(v -> {
            binding.etMessage.setText(R.string.texte_exemple_normal);
            binding.tilMessage.setError(null);
        });


        binding.etMessage.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s != null && s.length() > 0) {
                    binding.tilMessage.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnAnalyser.setOnClickListener(v -> {
            String texte = binding.etMessage.getText() != null ? binding.etMessage.getText().toString().trim() : "";
            if (texte.isEmpty()) {
                binding.tilMessage.setError(getString(R.string.erreur_vide));
            } else {
                binding.tilMessage.setError(null);
                viewModel.analyser(texte);
            }
        });
    }

    private void observerViewModel() {
        viewModel.getEtatServeur().observe(this, resultat -> {
            if (resultat == null) return;
            switch (resultat.etat) {
                case CHARGEMENT:
                    majPastille(R.string.serveur_verification, R.color.on_primary_20);
                    break;

                case SUCCES:
                    if (resultat.donnees != null && "ok".equals(resultat.donnees.getStatut())) {
                        majPastille(R.string.serveur_en_ligne, R.color.safe);
                    } else {
                        majPastille(R.string.serveur_hors_ligne, R.color.danger);
                    }
                    break;

                case ERREUR:
                    majPastille(R.string.serveur_hors_ligne, R.color.danger);
                    break;
            }
        });

        viewModel.getAnalyse().observe(this, resultat -> {
            if (resultat == null) return;
            switch (resultat.etat) {
                case CHARGEMENT:
                    binding.progress.setVisibility(View.VISIBLE);
                    binding.btnAnalyser.setEnabled(false);
                    binding.cardResultat.setVisibility(View.GONE);
                    break;

                case SUCCES:
                    binding.progress.setVisibility(View.GONE);
                    binding.btnAnalyser.setEnabled(true);
                    if (resultat.donnees != null) {
                        afficherResultat(resultat.donnees);
                    }
                    break;

                case ERREUR:
                    binding.progress.setVisibility(View.GONE);
                    binding.btnAnalyser.setEnabled(true);
                    binding.cardResultat.setVisibility(View.GONE);
                    Toast.makeText(this, resultat.message != null ? resultat.message : getString(R.string.erreur_vide), Toast.LENGTH_LONG).show();
                    break;
            }
        });
    }

    private void majPastille(int texte, int couleur) {
        binding.chipServeur.setText(texte);
        binding.chipServeur.setChipBackgroundColor(ColorStateList.valueOf(getColor(couleur)));
    }

    private void afficherResultat(ReponseAnalyse reponse) {
        if (reponse == null) return;
        binding.cardResultat.setVisibility(View.VISIBLE);

        if (reponse.isSpam()) {
            binding.cardResultat.setStrokeColor(getColor(R.color.danger));
            binding.tvVerdict.setText(R.string.verdict_spam);
            binding.tvVerdict.setTextColor(getColor(R.color.danger));
            binding.tvConseil.setText(R.string.conseil_spam);
        } else {
            binding.cardResultat.setStrokeColor(getColor(R.color.safe));
            binding.tvVerdict.setText(R.string.verdict_fiable);
            binding.tvVerdict.setTextColor(getColor(R.color.safe));
            binding.tvConseil.setText(R.string.conseil_fiable);
        }

        binding.tvConfiance.setText(getString(R.string.confiance_format, reponse.getConfiance()));
    }
}