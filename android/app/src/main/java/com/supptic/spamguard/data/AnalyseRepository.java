package com.supptic.spamguard.data;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.supptic.spamguard.model.Analyse;
import com.supptic.spamguard.model.EtatServeur;
import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.model.ReponseAnalyse;
import com.supptic.spamguard.model.RequeteAnalyse;
import com.supptic.spamguard.network.ApiService;
import com.supptic.spamguard.network.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AnalyseRepository {

    private static AnalyseRepository instance;
    private final ApiService api = RetrofitClient.getApi();
    private final MutableLiveData<List<Analyse>> historique = new MutableLiveData<>(new ArrayList<>());

    public static synchronized AnalyseRepository getInstance() {
        if (instance == null) instance = new AnalyseRepository();
        return instance;
    }

    public LiveData<List<Analyse>> getHistorique() {
        return historique;
    }

    public void analyser(String texte, Rappel<ReponseAnalyse> rappel) {
        executer(api.analyser(new RequeteAnalyse(texte)), resultat -> {
            if (resultat.etat == Resultat.Etat.SUCCES && resultat.donnees != null) {
                List<Analyse> currentList = historique.getValue();
                List<Analyse> liste = currentList != null ? new ArrayList<>(currentList) : new ArrayList<>();
                liste.add(0, new Analyse(texte, resultat.donnees));
                historique.setValue(liste);
            }
            if (rappel != null) {
                rappel.surResultat(resultat);
            }
        });
    }

    public void infosModele(Rappel<InfosModele> rappel) {
        executer(api.infosModele(), rappel);
    }

    public void viderHistorique() {
        historique.setValue(new ArrayList<>());
    }

    // --- LA METHODE QUI MANQUAIT ---
    public void verifierServeur(Rappel<EtatServeur> rappel) {
        executer(api.verifierSante(), rappel);
    }

    private <T> void executer(Call<T> appel, Rappel<T> rappel) {
        appel.enqueue(new Callback<T>() {
            @Override
            public void onResponse(Call<T> call, Response<T> response) {
                if (rappel == null) return;
                if (response.isSuccessful()) {
                    rappel.surResultat(Resultat.succes(response.body()));
                } else {
                    rappel.surResultat(Resultat.erreur(messageErreur(response)));
                }
            }

            @Override
            public void onFailure(Call<T> call, Throwable t) {
                if (rappel == null) return;
                String exceptionName = t.getClass().getSimpleName();
                String message = exceptionName + " : " + t.getMessage();
                Log.e("ERREUR_RESEAU", "Échec de la requête", t);
                rappel.surResultat(Resultat.erreur(message));
            }
        });
    }

    private String messageErreur(Response<?> response) {
        try {
            String corps = response.errorBody() != null ? response.errorBody().string() : "";
            if (!corps.trim().isEmpty()) {
                JsonElement element = JsonParser.parseString(corps);
                if (element.isJsonObject()) {
                    JsonObject obj = element.getAsJsonObject();
                    if (obj.has("message") && !obj.get("message").isJsonNull()) {
                        return obj.get("message").getAsString();
                    }
                    if (obj.has("detail") && !obj.get("detail").isJsonNull()) {
                        JsonElement detail = obj.get("detail");
                        if (detail.isJsonPrimitive()) {
                            return detail.getAsString();
                        } else {
                            return detail.toString();
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
        return "Erreur " + response.code();
    }
}