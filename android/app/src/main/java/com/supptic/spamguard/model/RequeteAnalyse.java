package com.supptic.spamguard.model;

import com.google.gson.annotations.SerializedName;

public class RequeteAnalyse {
    @SerializedName("texte")
    private final String texte;

    public RequeteAnalyse(String texte) {
        this.texte = texte;
    }

    public String getTexte() {
        return texte;
    }
}