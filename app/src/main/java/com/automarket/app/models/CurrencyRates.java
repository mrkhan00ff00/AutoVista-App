package com.automarket.app.models;

public class CurrencyRates {
    private String date;
    private double eurPerUsd;
    private double gbpPerUsd;
    private double jpyPerUsd;
    private double audPerUsd;

    public CurrencyRates(String date, double eurPerUsd, double gbpPerUsd, double jpyPerUsd, double audPerUsd) {
        this.date = date;
        this.eurPerUsd = eurPerUsd;
        this.gbpPerUsd = gbpPerUsd;
        this.jpyPerUsd = jpyPerUsd;
        this.audPerUsd = audPerUsd;
    }

    public String getDate() { return date; }
    public double getEurPerUsd() { return eurPerUsd; }
    public double getGbpPerUsd() { return gbpPerUsd; }
    public double getJpyPerUsd() { return jpyPerUsd; }
    public double getAudPerUsd() { return audPerUsd; }
}
