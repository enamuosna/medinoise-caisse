package sn.medinoise.caisse.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Session d'ouverture/fermeture d'une caisse */
public class SessionCaisse {
    private int id;
    private int caisseId;
    private int utilisateurId;
    private LocalDateTime dateOuverture;
    private LocalDateTime dateFermeture;
    private BigDecimal fondCaisse = BigDecimal.ZERO;
    private BigDecimal totalEspeces = BigDecimal.ZERO;
    private BigDecimal totalWave = BigDecimal.ZERO;
    private BigDecimal totalOm = BigDecimal.ZERO;
    private BigDecimal totalFree = BigDecimal.ZERO;
    private BigDecimal totalCredit = BigDecimal.ZERO;
    private String statut = "OUVERTE";
    private String observations;

    public SessionCaisse() {}

    public BigDecimal getTotalGeneral() {
        return totalEspeces.add(totalWave).add(totalOm).add(totalFree).add(totalCredit);
    }

    public int getId()                            { return id; }
    public void setId(int id)                     { this.id = id; }
    public int getCaisseId()                      { return caisseId; }
    public void setCaisseId(int c)                { this.caisseId = c; }
    public int getUtilisateurId()                 { return utilisateurId; }
    public void setUtilisateurId(int u)           { this.utilisateurId = u; }
    public LocalDateTime getDateOuverture()       { return dateOuverture; }
    public void setDateOuverture(LocalDateTime d) { this.dateOuverture = d; }
    public LocalDateTime getDateFermeture()       { return dateFermeture; }
    public void setDateFermeture(LocalDateTime d) { this.dateFermeture = d; }
    public BigDecimal getFondCaisse()             { return fondCaisse; }
    public void setFondCaisse(BigDecimal f)       { this.fondCaisse = f; }
    public BigDecimal getTotalEspeces()           { return totalEspeces; }
    public void setTotalEspeces(BigDecimal t)     { this.totalEspeces = t; }
    public BigDecimal getTotalWave()              { return totalWave; }
    public void setTotalWave(BigDecimal t)        { this.totalWave = t; }
    public BigDecimal getTotalOm()                { return totalOm; }
    public void setTotalOm(BigDecimal t)          { this.totalOm = t; }
    public BigDecimal getTotalFree()              { return totalFree; }
    public void setTotalFree(BigDecimal t)        { this.totalFree = t; }
    public BigDecimal getTotalCredit()            { return totalCredit; }
    public void setTotalCredit(BigDecimal t)      { this.totalCredit = t; }
    public String getStatut()                     { return statut; }
    public void setStatut(String s)               { this.statut = s; }
    public String getObservations()               { return observations; }
    public void setObservations(String o)         { this.observations = o; }
}
