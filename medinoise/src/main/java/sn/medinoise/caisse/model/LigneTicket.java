package sn.medinoise.caisse.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Ligne dans le ticket de caisse courant (non persisté) */
public class LigneTicket {
    private Produit produit;
    private BigDecimal quantite;
    private BigDecimal prixUnitaire;
    private BigDecimal remisePct = BigDecimal.ZERO;
    private BigDecimal tvaTaux;

    public LigneTicket(Produit produit, BigDecimal quantite) {
        this.produit = produit;
        this.quantite = quantite;
        this.prixUnitaire = produit.getPrixVenteTtc();
        this.tvaTaux = produit.getTvaTaux();
    }

    public BigDecimal getMontantBrutTtc() {
        return prixUnitaire.multiply(quantite).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal getMontantRemise() {
        if (remisePct.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return getMontantBrutTtc().multiply(remisePct)
               .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getMontantTtc() {
        return getMontantBrutTtc().subtract(getMontantRemise());
    }

    public BigDecimal getMontantHt() {
        BigDecimal coeff = BigDecimal.ONE.add(tvaTaux.divide(BigDecimal.valueOf(100)));
        return getMontantTtc().divide(coeff, 2, RoundingMode.HALF_UP);
    }

    public BigDecimal getMontantTva() {
        return getMontantTtc().subtract(getMontantHt());
    }

    public Produit getProduit()                   { return produit; }
    public void setProduit(Produit p)             { this.produit = p; }
    public BigDecimal getQuantite()               { return quantite; }
    public void setQuantite(BigDecimal q)         { this.quantite = q; }
    public BigDecimal getPrixUnitaire()           { return prixUnitaire; }
    public void setPrixUnitaire(BigDecimal p)     { this.prixUnitaire = p; }
    public BigDecimal getRemisePct()              { return remisePct; }
    public void setRemisePct(BigDecimal r)        { this.remisePct = r; }
    public BigDecimal getTvaTaux()                { return tvaTaux; }
    public void setTvaTaux(BigDecimal t)          { this.tvaTaux = t; }
}
