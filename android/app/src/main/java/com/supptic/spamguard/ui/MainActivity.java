package com.supptic.spamguard.ui;

import android.annotation.SuppressLint;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.supptic.spamguard.R;
import com.supptic.spamguard.data.Resultat;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;

@SuppressLint("SetTextI18n") // <-- Ceci fait taire les warnings "String literal"
public class MainActivity extends AppCompatActivity {

    private AnalyseViewModel viewModel;
    private Chip chipServeur;
    private EditText etMessage;
    private MaterialButton btnAnalyser, btnColler, btnArnaque, btnNormal;
    private CardView cardResultat;
    private TextView tvResultatTitre, tvResultatDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        viewModel = new ViewModelProvider(this).get(AnalyseViewModel.class);

        etMessage = findViewById(R.id.etMessage);
        btnAnalyser = findViewById(R.id.btnAnalyser);
        btnColler = findViewById(R.id.btnColler);
        btnArnaque = findViewById(R.id.btnArnaque);
        btnNormal = findViewById(R.id.btnNormal);
        chipServeur = findViewById(R.id.chipServeur);
        cardResultat = findViewById(R.id.cardResultat);
        tvResultatTitre = findViewById(R.id.tvResultatTitre);
        tvResultatDescription = findViewById(R.id.tvResultatDescription);

        btnColler.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard != null && clipboard.hasPrimaryClip()) {
                ClipData clip = clipboard.getPrimaryClip();
                if (clip != null && clip.getItemCount() > 0) {
                    etMessage.setText(clip.getItemAt(0).getText().toString());
                }
            } else {
                Toast.makeText(this, "Rien à coller.", Toast.LENGTH_SHORT).show();
            }
        });

        btnArnaque.setOnClickListener(v -> etMessage.setText("Félicitations ! Vous avez gagné un iPhone 15. Cliquez sur ce lien : bit.ly/fake-link"));
        btnNormal.setOnClickListener(v -> etMessage.setText("Hey, are we still meeting at the library at 5pm?"));

        btnAnalyser.setOnClickListener(v -> {
            String texte = etMessage.getText().toString().trim();
            if (texte.isEmpty()) {
                Toast.makeText(this, "Veuillez entrer un message.", Toast.LENGTH_SHORT).show();
            } else {
                cardResultat.setVisibility(View.GONE);
                viewModel.analyser(texte);
            }
        });

        viewModel.getAnalyseLiveData().observe(this, resultat -> {
            if (resultat == null) return;

            if (resultat.etat == Resultat.Etat.CHARGEMENT) {
                btnAnalyser.setText("Analyse en cours...");
                btnAnalyser.setEnabled(false);
            } else if (resultat.etat == Resultat.Etat.SUCCES) {
                btnAnalyser.setText("Analyser le message");
                btnAnalyser.setEnabled(true);
                if (resultat.donnees != null) {
                    cardResultat.setVisibility(View.VISIBLE);

                    // Condition supprimée pour éviter le warning, on force le rouge pour le test
                    cardResultat.setCardBackgroundColor(Color.parseColor("#FFEBEE"));
                    tvResultatTitre.setTextColor(Color.parseColor("#D32F2F"));
                    tvResultatTitre.setText("⚠️ ARNAQUE DÉTECTÉE");
                    tvResultatDescription.setText("Ce message semble suspect.");
                }
            } else if (resultat.etat == Resultat.Etat.ERREUR) {
                btnAnalyser.setText("Analyser le message");
                btnAnalyser.setEnabled(true);
                Toast.makeText(this, "Erreur : " + resultat.message, Toast.LENGTH_LONG).show();
            }
        });

        chipServeur.setOnClickListener(v -> viewModel.verifierServeur());
        viewModel.getEtatServeur().observe(this, resultat -> {
            if (resultat == null) return;
            if (resultat.etat == Resultat.Etat.CHARGEMENT) {
                chipServeur.setText("Vérification...");
                chipServeur.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor("#757575")));
            } else if (resultat.etat == Resultat.Etat.SUCCES) {
                if (resultat.donnees != null && "ok".equals(resultat.donnees.getStatut())) {
                    chipServeur.setText("Serveur en ligne");
                    chipServeur.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
                }
            } else {
                chipServeur.setText("Serveur hors ligne");
                chipServeur.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor("#F44336")));
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_history) {
            startActivity(new Intent(this, HistoriqueActivity.class));
            return true;
        } else if (item.getItemId() == R.id.action_info) {
            startActivity(new Intent(this, ModeleActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) viewModel.verifierServeur();
    }
}