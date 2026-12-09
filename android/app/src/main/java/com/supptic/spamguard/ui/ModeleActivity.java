package com.supptic.spamguard.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.supptic.spamguard.R;
import com.supptic.spamguard.data.Resultat;
import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;

import java.util.Locale;

public class ModeleActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_modele);

        // 1. Configuration de la barre du haut (retour)
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        // 2. Récupération des vues
        View contenu = findViewById(R.id.contenu);
        View progress = findViewById(R.id.progress);
        View layoutErreur = findViewById(R.id.layoutErreur);
        View btnReessayer = findViewById(R.id.btnReessayer);

        // 3. Connexion au ViewModel
        AnalyseViewModel viewModel = new ViewModelProvider(this).get(AnalyseViewModel.class);

        // 4. Observation de l'état (Chargement / Succès / Erreur)
        viewModel.getInfos().observe(this, resultat -> {
            if (resultat == null) return;

            progress.setVisibility(resultat.etat == Resultat.Etat.CHARGEMENT ? View.VISIBLE : View.GONE);

            switch (resultat.etat) {
                case CHARGEMENT:
                    contenu.setVisibility(View.GONE);
                    layoutErreur.setVisibility(View.GONE);
                    break;
                case SUCCES:
                    if (resultat.donnees != null) {
                        contenu.setVisibility(View.VISIBLE);
                        layoutErreur.setVisibility(View.GONE);
                        afficher(resultat.donnees);
                    }
                    break;
                case ERREUR:
                    contenu.setVisibility(View.GONE);
                    layoutErreur.setVisibility(View.VISIBLE);
                    TextView tvErreur = findViewById(R.id.tvErreur);
                    if (tvErreur != null) {
                        tvErreur.setText(resultat.message != null ? resultat.message : "Erreur inconnue");
                    }
                    break;
            }
        });

        // 5. Bouton Réessayer en cas d'erreur
        btnReessayer.setOnClickListener(v -> viewModel.chargerInfos());

        // 6. Charger les données au démarrage (si ce n'est pas déjà fait)
        if (viewModel.getInfos().getValue() == null) {
            viewModel.chargerInfos();
        }
    }

    private void afficher(InfosModele m) {
        if (m == null) return;
        TextView tvAlgorithme = findViewById(R.id.tvAlgorithme);
        TextView tvDate = findViewById(R.id.tvDate);
        TextView tvNbEntrainement = findViewById(R.id.tvNbEntrainement);
        TextView tvNbTest = findViewById(R.id.tvNbTest);

        if (tvAlgorithme != null) {
            tvAlgorithme.setText(m.getAlgorithme() != null ? m.getAlgorithme() : "");
        }
        if (tvDate != null) {
            tvDate.setText(getString(R.string.date_format, m.getDateEntrainement() != null ? m.getDateEntrainement() : "N/A"));
        }

        // Remplissage des 4 tuiles
        remplirTuile(R.id.tuileExactitude, R.string.metrique_exactitude, R.string.aide_exactitude, m.getExactitude());
        remplirTuile(R.id.tuilePrecision, R.string.metrique_precision, R.string.aide_precision, m.getPrecisionSpam());
        remplirTuile(R.id.tuileRappel, R.string.metrique_rappel, R.string.aide_rappel, m.getRappelSpam());
        remplirTuile(R.id.tuileF1, R.string.metrique_f1, R.string.aide_f1, m.getF1Spam());

        // Remplissage des données d'entraînement
        if (tvNbEntrainement != null) {
            tvNbEntrainement.setText(getString(R.string.nb_entrainement_format, m.getNbEntrainement()));
        }
        if (tvNbTest != null) {
            tvNbTest.setText(getString(R.string.nb_test_format, m.getNbTest()));
        }
    }

    private void remplirTuile(int idTuile, int libelle, int aide, double valeur) {
        View tuile = findViewById(idTuile);
        if (tuile == null) return;

        double pourcentage = valeur <= 1.0 ? valeur * 100.0 : valeur;
        int progressPercent = (int) Math.round(pourcentage);

        TextView tvValeur = tuile.findViewById(R.id.tvValeur);
        TextView tvLibelle = tuile.findViewById(R.id.tvLibelle);
        TextView tvAide = tuile.findViewById(R.id.tvAide);
        LinearProgressIndicator barre = tuile.findViewById(R.id.barre);

        if (tvValeur != null) {
            tvValeur.setText(String.format(Locale.FRANCE, "%.1f %%", pourcentage));
        }
        if (tvLibelle != null) {
            tvLibelle.setText(libelle);
        }
        if (tvAide != null) {
            tvAide.setText(aide);
        }
        if (barre != null) {
            barre.setProgressCompat(progressPercent, true);
        }
    }
}