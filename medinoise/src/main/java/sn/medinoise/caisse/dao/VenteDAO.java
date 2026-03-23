package sn.medinoise.caisse.dao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.medinoise.caisse.config.DatabaseConfig;
import sn.medinoise.caisse.model.LigneTicket;
import sn.medinoise.caisse.model.Vente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VenteDAO {

    private static final Logger log = LoggerFactory.getLogger(VenteDAO.class);

    /** Sauvegarde complète d'une vente avec ses lignes en transaction */
    public int sauvegarder(Vente vente) {
        String sqlVente = """
            INSERT INTO ventes (numero_ticket, session_id, caisse_id, caissier_id,
                date_vente, montant_ht, montant_tva, montant_ttc,
                remise_pct, remise_montant, montant_paye, monnaie_rendue,
                mode_paiement, statut, client_nom, client_telephone, reference_paiement)
            VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?::mode_paiement,?::statut_vente,?,?,?)
            """;
        String sqlLigne = """
            INSERT INTO lignes_vente (vente_id, produit_id, designation, quantite,
                prix_unitaire, tva_taux, remise_pct, montant_ht, montant_ttc)
            VALUES (?,?,?,?,?,?,?,?,?)
            """;
        String sqlUpdateSession = """
            UPDATE sessions_caisse SET
                total_especes = total_especes + ?,
                total_wave    = total_wave    + ?,
                total_om      = total_om      + ?,
                total_free    = total_free    + ?
            WHERE id = ?
            """;

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            try {
                // 1. Insérer la vente
                int venteId;
                try (PreparedStatement ps = conn.prepareStatement(sqlVente, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, vente.getNumeroTicket());
                    ps.setInt(2, vente.getSessionId());
                    ps.setInt(3, vente.getCaisseId());
                    ps.setInt(4, vente.getCaissierId());
                    ps.setTimestamp(5, Timestamp.valueOf(vente.getDateVente()));
                    ps.setBigDecimal(6, vente.getMontantHt());
                    ps.setBigDecimal(7, vente.getMontantTva());
                    ps.setBigDecimal(8, vente.getMontantTtc());
                    ps.setBigDecimal(9, vente.getRemisePct());
                    ps.setBigDecimal(10, vente.getRemiseMontant());
                    ps.setBigDecimal(11, vente.getMontantPaye());
                    ps.setBigDecimal(12, vente.getMonnaieRendue());
                    ps.setString(13, vente.getModePaiement().name());
                    ps.setString(14, vente.getStatut().name());
                    ps.setString(15, vente.getClientNom());
                    ps.setString(16, vente.getClientTelephone());
                    ps.setString(17, vente.getReferencePaiement());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        venteId = rs.getInt(1);
                    }
                }
                vente.setId(venteId);

                // 2. Lignes de vente
                try (PreparedStatement ps = conn.prepareStatement(sqlLigne)) {
                    for (LigneTicket l : vente.getLignes()) {
                        ps.setInt(1, venteId);
                        ps.setInt(2, l.getProduit().getId());
                        ps.setString(3, l.getProduit().getDesignation());
                        ps.setBigDecimal(4, l.getQuantite());
                        ps.setBigDecimal(5, l.getPrixUnitaire());
                        ps.setBigDecimal(6, l.getTvaTaux());
                        ps.setBigDecimal(7, l.getRemisePct());
                        ps.setBigDecimal(8, l.getMontantHt());
                        ps.setBigDecimal(9, l.getMontantTtc());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                // 3. Mise à jour session
                java.math.BigDecimal z = java.math.BigDecimal.ZERO;
                java.math.BigDecimal montant = vente.getMontantTtc();
                try (PreparedStatement ps = conn.prepareStatement(sqlUpdateSession)) {
                    ps.setBigDecimal(1, vente.getModePaiement() == Vente.ModePaiement.ESPECES ? montant : z);
                    ps.setBigDecimal(2, vente.getModePaiement() == Vente.ModePaiement.WAVE ? montant : z);
                    ps.setBigDecimal(3, vente.getModePaiement() == Vente.ModePaiement.ORANGE_MONEY ? montant : z);
                    ps.setBigDecimal(4, vente.getModePaiement() == Vente.ModePaiement.FREE_MONEY ? montant : z);
                    ps.setInt(5, vente.getSessionId());
                    ps.executeUpdate();
                }

                conn.commit();
                log.info("Vente #{} sauvegardée — {} FCFA", vente.getNumeroTicket(), vente.getMontantTtc());
                return venteId;

            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            log.error("Erreur sauvegarde vente: {}", e.getMessage(), e);
            return -1;
        }
    }

    public List<Vente> findBySession(int sessionId) {
        List<Vente> liste = new ArrayList<>();
        String sql = "SELECT * FROM ventes WHERE session_id=? ORDER BY date_vente DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapperVente(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur findBySession: {}", e.getMessage(), e);
        }
        return liste;
    }

    public boolean annuler(int venteId, int utilisateurId) {
        String sql = "UPDATE ventes SET statut='ANNULEE' WHERE id=? AND statut='VALIDEE'";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, venteId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Erreur annulation vente: {}", e.getMessage(), e);
            return false;
        }
    }

    private Vente mapperVente(ResultSet rs) throws SQLException {
        Vente v = new Vente();
        v.setId(rs.getInt("id"));
        v.setNumeroTicket(rs.getString("numero_ticket"));
        v.setSessionId(rs.getInt("session_id"));
        v.setCaisseId(rs.getInt("caisse_id"));
        v.setMontantHt(rs.getBigDecimal("montant_ht"));
        v.setMontantTva(rs.getBigDecimal("montant_tva"));
        v.setMontantTtc(rs.getBigDecimal("montant_ttc"));
        v.setMontantPaye(rs.getBigDecimal("montant_paye"));
        v.setModePaiement(Vente.ModePaiement.valueOf(rs.getString("mode_paiement")));
        v.setStatut(Vente.StatutVente.valueOf(rs.getString("statut")));
        v.setClientNom(rs.getString("client_nom"));
        Timestamp ts = rs.getTimestamp("date_vente");
        if (ts != null) v.setDateVente(ts.toLocalDateTime());
        return v;
    }
}
