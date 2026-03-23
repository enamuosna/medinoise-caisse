package sn.medinoise.caisse.model;

import java.time.LocalDateTime;

public class Caisse {
    private int id;
    private String code;
    private String nom;
    private String localisation;
    private boolean actif;
    private LocalDateTime createdAt;

    public Caisse() {}
    public Caisse(int id, String code, String nom, String localisation, boolean actif) {
        this.id = id; this.code = code; this.nom = nom;
        this.localisation = localisation; this.actif = actif;
    }

    @Override public String toString() { return code + " — " + nom; }

    public int getId()                         { return id; }
    public void setId(int id)                  { this.id = id; }
    public String getCode()                    { return code; }
    public void setCode(String c)              { this.code = c; }
    public String getNom()                     { return nom; }
    public void setNom(String n)               { this.nom = n; }
    public String getLocalisation()            { return localisation; }
    public void setLocalisation(String l)      { this.localisation = l; }
    public boolean isActif()                   { return actif; }
    public void setActif(boolean a)            { this.actif = a; }
    public LocalDateTime getCreatedAt()        { return createdAt; }
    public void setCreatedAt(LocalDateTime dt) { this.createdAt = dt; }
}
