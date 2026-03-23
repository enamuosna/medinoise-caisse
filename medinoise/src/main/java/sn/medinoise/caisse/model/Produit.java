package sn.medinoise.caisse.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Produit {
    private int id;
    private String reference;
    private String designation;
    private int categorieId;
    private String categorieLibelle;
    private String familleLibelle;
    private String familleCouleur;
    private String familleIcone;
    private BigDecimal prixVenteTtc;
    private BigDecimal prixAchatHt;
    private BigDecimal tvaTaux;
    private String uniteVente;
    private int stockAlerte;
    private boolean actif;
    private String description;
    private String imagePath;
    private String codeBarre;
    private BigDecimal stockDisponible;

    public Produit() {}

    public BigDecimal getPrixHt() {
        if (prixVenteTtc == null || tvaTaux == null) return BigDecimal.ZERO;
        BigDecimal diviseur = BigDecimal.ONE.add(tvaTaux.divide(BigDecimal.valueOf(100)));
        return prixVenteTtc.divide(diviseur, 2, java.math.RoundingMode.HALF_UP);
    }

    public BigDecimal getMontantTva() {
        return prixVenteTtc.subtract(getPrixHt());
    }

    @Override public String toString() { return designation; }

    // Getters/Setters
    public int getId()                           { return id; }
    public void setId(int id)                    { this.id = id; }
    public String getReference()                 { return reference; }
    public void setReference(String r)           { this.reference = r; }
    public String getDesignation()               { return designation; }
    public void setDesignation(String d)         { this.designation = d; }
    public int getCategorieId()                  { return categorieId; }
    public void setCategorieId(int c)            { this.categorieId = c; }
    public String getCategorieLibelle()          { return categorieLibelle; }
    public void setCategorieLibelle(String c)    { this.categorieLibelle = c; }
    public String getFamilleLibelle()            { return familleLibelle; }
    public void setFamilleLibelle(String f)      { this.familleLibelle = f; }
    public String getFamilleCouleur()            { return familleCouleur; }
    public void setFamilleCouleur(String f)      { this.familleCouleur = f; }
    public String getFamilleIcone()              { return familleIcone; }
    public void setFamilleIcone(String f)        { this.familleIcone = f; }
    public BigDecimal getPrixVenteTtc()          { return prixVenteTtc; }
    public void setPrixVenteTtc(BigDecimal p)    { this.prixVenteTtc = p; }
    public BigDecimal getPrixAchatHt()           { return prixAchatHt; }
    public void setPrixAchatHt(BigDecimal p)     { this.prixAchatHt = p; }
    public BigDecimal getTvaTaux()               { return tvaTaux; }
    public void setTvaTaux(BigDecimal t)         { this.tvaTaux = t; }
    public String getUniteVente()                { return uniteVente; }
    public void setUniteVente(String u)          { this.uniteVente = u; }
    public int getStockAlerte()                  { return stockAlerte; }
    public void setStockAlerte(int s)            { this.stockAlerte = s; }
    public boolean isActif()                     { return actif; }
    public void setActif(boolean a)              { this.actif = a; }
    public String getDescription()               { return description; }
    public void setDescription(String d)         { this.description = d; }
    public String getImagePath()                 { return imagePath; }
    public void setImagePath(String i)           { this.imagePath = i; }
    public String getCodeBarre()                 { return codeBarre; }
    public void setCodeBarre(String c)           { this.codeBarre = c; }
    public BigDecimal getStockDisponible()       { return stockDisponible; }
    public void setStockDisponible(BigDecimal s) { this.stockDisponible = s; }
}
