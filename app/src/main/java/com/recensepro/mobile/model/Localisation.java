package com.recensepro.mobile.model;

public class Localisation {
    private Long localisationId;
    private String region;
    private String departement;
    private String arrondissement;
    private String quartier;

    public Localisation() { }

    public Localisation(Long localisationId, String region, String departement,
                        String arrondissement, String quartier) {
        this.localisationId = localisationId;
        this.region = region;
        this.departement = departement;
        this.arrondissement = arrondissement;
        this.quartier = quartier;
    }

    public Long getLocalisationId() { return localisationId; }
    public String getRegion() { return region; }
    public String getDepartement() { return departement; }
    public String getArrondissement() { return arrondissement; }
    public String getQuartier() { return quartier; }

    @Override
    public String toString() {
        return quartier + " - " + arrondissement + " (" + region + ")";
    }
}
