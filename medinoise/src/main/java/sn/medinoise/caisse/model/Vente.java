package sn.medinoise.caisse.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Vente {
    private int id;
    private String numeroTicket;
    private int sessionId;
    private int caisseId;
    private int caissierId;
    private LocalDateTime dateVente;
    private BigDecimal montantHt = BigDecimal.ZERO;
    private BigDecimal montantTva = BigDecimal.ZERO;
    private BigDecimal montantTtc = BigDecimal.ZERO;
    private BigDecimal remisePct = BigDecimal.ZERO;
    private BigDecimal remiseMontant = BigDecimal.ZERO;
    private BigDecimal montantPaye = BigDecimal.ZERO;
    private BigDecimal monnaieRendue = BigDecimal.ZERO;
    private ModePaiement modePaiement = ModePaiement.ESPECES;
    private StatutVente statut = StatutVente.EN_COURS;
    private String clientNom;
    private String clientTelephone;
    private String referencePaiement;
    private String observations;
    private boolean imprime;
    private List<LigneTicket> lignes = new ArrayList<>();

    public enum ModePaiement {
        ESPECES("Espèces"), WAVE("Wave"), ORANGE_MONEY("Orange Money"),
        FREE_MONEY("Free Money"), CREDIT("Crédit"), MIXTE("Mixte");
        private final String libelle;
        ModePaiement(String l) { this.libelle = l; }
        public String getLibelle() { return libelle; }
    }

    public enum StatutVente { EN_COURS, VALIDEE, ANNULEE, REMBOURSEE }

    public Vente() { this.dateVente = LocalDateTime.now(); }

    public void ajouterLigne(Produit produit, BigDecimal quantite) {
        // Vérifier si produit déjà dans ticket
        for (LigneTicket l : lignes) {
            if (l.getProduit().getId() == produit.getId()) {
                l.setQuantite(l.getQuantite().add(quantite));
                recalculer();
                return;
            }
        }
        lignes.add(new LigneTicket(produit, quantite));
        recalculer();
    }

    public void supprimerLigne(int index) {
        if (index >= 0 && index < lignes.size()) {
            lignes.remove(index);
            recalculer();
        }
    }

    public void recalculer() {
        montantHt = BigDecimal.ZERO;
        montantTva = BigDecimal.ZERO;
        montantTtc = BigDecimal.ZERO;
        for (LigneTicket l : lignes) {
            montantHt = montantHt.add(l.getMontantHt());
            montantTva = montantTva.add(l.getMontantTva());
            montantTtc = montantTtc.add(l.getMontantTtc());
        }
        // Remise globale
        if (remisePct.compareTo(BigDecimal.ZERO) > 0) {
            remiseMontant = montantTtc.multiply(remisePct)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
            montantTtc = montantTtc.subtract(remiseMontant);
        }
    }

    public BigDecimal getMonnaieRendue() {
        BigDecimal rendu = montantPaye.subtract(montantTtc);
        return rendu.compareTo(BigDecimal.ZERO) > 0 ? rendu : BigDecimal.ZERO;
    }

    public boolean estSolde() {
        return montantPaye.compareTo(montantTtc) >= 0;
    }

    public void vider() {
        lignes.clear();
        montantHt = montantTva = montantTtc = remisePct = remiseMontant =
        montantPaye = monnaieRendue = BigDecimal.ZERO;
        modePaiement = ModePaiement.ESPECES;
        clientNom = null; clientTelephone = null; referencePaiement = null;
    }

    // Getters / Setters
    public int getId()                               { return id; }
    public void setId(int id)                        { this.id = id; }
    public String getNumeroTicket()                  { return numeroTicket; }
    public void setNumeroTicket(String n)            { this.numeroTicket = n; }
    public int getSessionId()                        { return sessionId; }
    public void setSessionId(int s)                  { this.sessionId = s; }
    public int getCaisseId()                         { return caisseId; }
    public void setCaisseId(int c)                   { this.caisseId = c; }
    public int getCaissierIdId()                     { return caissierIdId; }
    public int getCaissierId()                       { return caissierIdId; }
    private int caissierIdId;
    public void setCaissierIdId(int c)               { this.caissierIdId = c; }
    public void setCaissierId(int c)                 { this.caissierIdId = c; }
    public LocalDateTime getDateVente()              { return dateVente; }
    public void setDateVente(LocalDateTime d)        { this.dateVente = d; }
    public BigDecimal getMontantHt()                 { return montantHt; }
    public void setMontantHt(BigDecimal m)           { this.montantHt = m; }
    public BigDecimal getMontantTva()                { return montantTva; }
    public void setMontantTva(BigDecimal m)          { this.montantTva = m; }
    public BigDecimal getMontantTtc()                { return montantTtc; }
    public void setMontantTtc(BigDecimal m)          { this.montantTtc = m; }
    public BigDecimal getRemisePct()                 { return remisePct; }
    public void setRemisePct(BigDecimal r)           { this.remisePct = r; recalculer(); }
    public BigDecimal getRemiseMontant()             { return remiseMontant; }
    public void setRemiseMontant(BigDecimal r)       { this.remiseMontant = r; }
    public BigDecimal getMontantPaye()               { return montantPaye; }
    public void setMontantPaye(BigDecimal m)         { this.montantPaye = m; }
    public void setMonnaieRendue(BigDecimal m)       { this.monnaieRendue = m; }
    public ModePaiement getModePaiement()            { return modePaiement; }
    public void setModePaiement(ModePaiement m)      { this.modePaiement = m; }
    public StatutVente getStatut()                   { return statut; }
    public void setStatut(StatutVente s)             { this.statut = s; }
    public String getClientNom()                     { return clientNom; }
    public void setClientNom(String c)               { this.clientNom = c; }
    public String getClientTelephone()               { return clientTelephone; }
    public void setClientTelephone(String c)         { this.clientTelephone = c; }
    public String getReferencePaiement()             { return referencePaiement; }
    public void setReferencePaiement(String r)       { this.referencePaiement = r; }
    public String getObservations()                  { return observations; }
    public void setObservations(String o)            { this.observations = o; }
    public boolean isImprime()                       { return imprime; }
    public void setImprime(boolean i)                { this.imprime = i; }
    public List<LigneTicket> getLignes()             { return lignes; }
    public void setLignes(List<LigneTicket> l)       { this.lignes = l; }
}
