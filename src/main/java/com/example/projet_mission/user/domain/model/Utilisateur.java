package com.example.projet_mission.user.domain.model;

// ✅ Java pur: pas de @Entity, pas de Spring, pas de JPA
public abstract class Utilisateur {

    private Long id;
    private String nom;
    private String prenom;
    private Integer cin;
    private String email;
    private String telephone;
    private String motDePasse;

    public abstract Role getRole();

    // Getters / Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public Integer getCin() { return cin; }
    public void setCin(Integer cin) { this.cin = cin; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public String getMotDePasse() { return motDePasse; }
    public void setMotDePasse(String motDePasse) { this.motDePasse = motDePasse; }
}
