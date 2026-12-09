package com.supptic.spamguard.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.supptic.spamguard.data.AnalyseRepository;
import com.supptic.spamguard.data.Resultat;
import com.supptic.spamguard.model.Analyse;
import com.supptic.spamguard.model.EtatServeur; // L'IMPORT QUI MANQUAIT
import com.supptic.spamguard.model.InfosModele;
import com.supptic.spamguard.model.ReponseAnalyse;

import java.util.List;

public class AnalyseViewModel extends ViewModel {

    private final AnalyseRepository repository;

    private final MutableLiveData<Resultat<ReponseAnalyse>> analyseLiveData = new MutableLiveData<>();
    private final MutableLiveData<Resultat<InfosModele>> infosLiveData = new MutableLiveData<>();
    private final MutableLiveData<Resultat<EtatServeur>> etatServeurLiveData = new MutableLiveData<>();

    public AnalyseViewModel() {
        repository = AnalyseRepository.getInstance();
    }

    public LiveData<List<Analyse>> getHistorique() {
        return repository.getHistorique();
    }

    public LiveData<Resultat<ReponseAnalyse>> getAnalyseLiveData() {
        return analyseLiveData;
    }

    public void analyser(String texte) {
        analyseLiveData.setValue(Resultat.chargement());
        repository.analyser(texte, resultat -> analyseLiveData.postValue(resultat));
    }

    public LiveData<Resultat<InfosModele>> getInfos() {
        return infosLiveData;
    }

    public void chargerInfos() {
        infosLiveData.setValue(Resultat.chargement());
        repository.infosModele(resultat -> infosLiveData.postValue(resultat));
    }

    public void viderHistorique() {
        repository.viderHistorique();
    }

    public LiveData<Resultat<EtatServeur>> getEtatServeur() {
        return etatServeurLiveData;
    }

    public void verifierServeur() {
        etatServeurLiveData.setValue(Resultat.chargement());
        repository.verifierServeur(resultat -> etatServeurLiveData.postValue(resultat));
    }
}