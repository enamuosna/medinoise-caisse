package sn.medinoise.caisse.model;

import java.time.LocalDateTime;

public class Utilisateur {
    private int id;
    private String matricule;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String motDePasse;
    private RoleUtilisateur role;
    private boolean actif;
    private LocalDateTime createdAt;

    public enum RoleUtilisateur {
        CAISSIER, RESPONSABLE_CAISSE, COMPTABLE_MATIERES,
        ORDONNATEUR_MATIERES, MAGASINIER_FICHISTE, SERVICE_DEMANDEUR, ADMIN;

        public String getLibelle() {
            return switch (this) {
                case CAISSIER              -> "Caissier(ère)";
                case RESPONSABLE_CAISSE    -> "Responsable Caisse";
                case COMPTABLE_MATIERES    -> "Comptable des Matières";
                case ORDONNATEUR_MATIERES  -> "Ordonnateur des Matières";
                case MAGASINIER_FICHISTE   -> "Magasinier Fichiste";
                case SERVICE_DEMANDEUR     -> "Service Demandeur";
                case ADMIN                 -> "Administrateur";
            };
        }
    }

    public Utilisateur() {}
    public Utilisateur(int id, String matricule, String nom, String prenom,
                       String email, String telephone, RoleUtilisateur role, boolean actif) {
        this.id = id; this.matricule = matricule; this.nom = nom; this.prenom = prenom;
        this.email = email; this.telephone = telephone; this.role = role; this.actif = actif;
    }

    public String getNomComplet() { return prenom + " " + nom.toUpperCase(); }

    // Getters/Setters
    public int getId()                         { return id; }
    public void setId(int id)                  { this.id = id; }
    public String getMatricule()               { return matricule; }
    public void setMatricule(String m)         { this.matricule = m; }
    public String getNom()                     { return nom; }
    public void setNom(String n)               { this.nom = n; }
    public String getPrenom()                  { return prenom; }
    public void setPrenom(String p)            { this.prenom = p; }
    public String getEmail()                   { return email; }
    public void setEmail(String e)             { this.email = e; }
    public String getTelephone()               { return telephone; }
    public void setTelephone(String t)         { this.telephone = t; }
    public String getMotDePasse()              { return motDePasse; }
    public void setMotDePasse(String m)        { this.motDePasse = m; }
    public RoleUtilisateur getRole()           { return role; }
    public void setRole(RoleUtilisateur r)     { this.role = r; }
    public boolean isActif()                   { return actif; }
    public void setActif(boolean a)            { this.actif = a; }
    public LocalDateTime getCreatedAt()        { return createdAt; }
    public void setCreatedAt(LocalDateTime dt) { this.createdAt = dt; }
}
