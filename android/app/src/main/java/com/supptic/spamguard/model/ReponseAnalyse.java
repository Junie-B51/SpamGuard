package com.supptic.spamguard.model;

import com.google.gson.annotations.SerializedName;

public class ReponseAnalyse {
    private boolean spam;
    private String label;
    @SerializedName("probabilite_spam") private double probabiliteSpam;

    public boolean isSpam() {
        return spam;
    }

    public String getLabel() {
        return label;
    }

    public double getProbabiliteSpam() {
        return probabiliteSpam;
    }

    public int getConfiance() {
        double prob = probabiliteSpam <= 1.0 ? probabiliteSpam : probabiliteSpam / 100.0;
        double p = spam ? prob : 1.0 - prob;
        return (int) Math.round(p * 100.0);
    }
}