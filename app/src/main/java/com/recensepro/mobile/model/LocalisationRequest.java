package com.recensepro.mobile.model;

public class LocalisationRequest {
    private final String region;
    private final String departement;
    private final String arrondissement;
    private final String quartier;

    public LocalisationRequest(String region, String departement,
                               String arrondissement, String quartier) {
        this.region = region;
        this.departement = departement;
        this.arrondissement = arrondissement;
        this.quartier = quartier;
    }

    public String getRegion() { return region; }
    public String getDepartement() { return departement; }
    public String getArrondissement() { return arrondissement; }
    public String getQuartier() { return quartier; }
}
