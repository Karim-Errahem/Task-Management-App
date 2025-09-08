package com.example.mylist;

public class Tache {
    private String titre;
    private String contenu;
    private String date;

    // Constructeur
    public Tache(String titre, String contenu, String date) {
        this.titre = titre;
        this.contenu = contenu;
        this.date = date;
    }

    // Getters
    public String getTitre() {
        return titre;
    }

    public String getContenu() {
        return contenu;
    }

    public String getDate() {
        return date;
    }
    public Tache() {

    }

    // Setters
    public void setTitre(String titre) {
        this.titre = titre;
    }

    public void setContenu(String contenu) {
        this.contenu = contenu;
    }

    public void setDate(String date) {
        this.date = date;
    }


}
