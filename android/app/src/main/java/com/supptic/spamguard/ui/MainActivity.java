package com.supptic.spamguard.ui;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.supptic.spamguard.R;
import com.supptic.spamguard.viewmodel.AnalyseViewModel;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // On garde le layout par défaut pour le moment (on le changera à l'étape 4)
        setContentView(R.layout.activity_main);

        // --- TEST TEMPORAIRE LOGCAT ---
        AnalyseViewModel vm = new ViewModelProvider(this).get(AnalyseViewModel.class);

        vm.getAnalyse().observe(this, r -> Log.d("SpamGuard", r.etat + " → "
                + (r.donnees != null ? r.donnees.getLabel() + " " + r.donnees.getConfiance() + "%" : r.message)));

        vm.analyser("WINNER!! Claim your free prize now, call 09061701461");
        // -------------------------------
    }
}