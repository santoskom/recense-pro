package com.recensepro.mobile.model;

public class Personne {
    private Long id;
    private String numeroCni;
    private String nom;
    private String prenom;
    private String dateNaissance;
    private int age;
    private String sexe;
    private String telephone;
    private String profession;
    private String situationMatrimoniale;
    private int nombreEnfants;
    private Localisation localisation;

    public Personne() { }

    /** Utilisé par le mode démo pour fabriquer une fiche. */
    public Personne(Long id, PersonneRequest r, int age, Localisation localisation) {
        this.id = id;
        this.numeroCni = r.getNumeroCni();
        this.nom = r.getNom();
        this.prenom = r.getPrenom();
        this.dateNaissance = r.getDateNaissance();
        this.age = age;
        this.sexe = r.getSexe();
        this.telephone = r.getTelephone();
        this.profession = r.getProfession();
        this.situationMatrimoniale = r.getSituationMatrimoniale();
        this.nombreEnfants = r.getNombreEnfants();
        this.localisation = localisation;
    }

    public Long getId() { return id; }
    public String getNumeroCni() { return numeroCni; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getDateNaissance() { return dateNaissance; }
    public int getAge() { return age; }
    public String getSexe() { return sexe; }
    public String getTelephone() { return telephone; }
    public String getProfession() { return profession; }
    public String getSituationMatrimoniale() { return situationMatrimoniale; }
    public int getNombreEnfants() { return nombreEnfants; }
    public Localisation getLocalisation() { return localisation; }

    public String getNomComplet() {
        return prenom == null || prenom.isEmpty() ? nom : nom + " " + prenom;
    }
}
