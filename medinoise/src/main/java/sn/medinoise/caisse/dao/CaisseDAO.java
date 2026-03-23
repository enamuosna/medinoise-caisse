package sn.medinoise.caisse.dao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.medinoise.caisse.config.DatabaseConfig;
import sn.medinoise.caisse.model.Caisse;
import sn.medinoise.caisse.model.SessionCaisse;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CaisseDAO {

    private static final Logger log = LoggerFactory.getLogger(CaisseDAO.class);

    public List<Caisse> findActives() {
        List<Caisse> liste = new ArrayList<>();
        String sql = "SELECT * FROM caisses WHERE actif=TRUE ORDER BY code";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Caisse(rs.getInt("id"), rs.getString("code"),
                    rs.getString("nom"), rs.getString("localisation"), rs.getBoolean("actif")));
            }
        } catch (SQLException e) {
            log.error("Erreur findActives caisses: {}", e.getMessage(), e);
        }
        return liste;
    }

    public int ouvrirSession(int caisseId, int utilisateurId, BigDecimal fondCaisse) {
        String sql = """
            INSERT INTO sessions_caisse (caisse_id, utilisateur_id, fond_caisse, statut)
            VALUES (?,?,?,'OUVERTE')
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, caisseId);
            ps.setInt(2, utilisateurId);
            ps.setBigDecimal(3, fondCaisse);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            log.error("Erreur ouverture session: {}", e.getMessage(), e);
        }
        return -1;
    }

    public boolean fermerSession(int sessionId, String observations) {
        String sql = """
            UPDATE sessions_caisse
            SET date_fermeture=NOW(), statut='FERMEE', observations=?
            WHERE id=?
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, observations);
            ps.setInt(2, sessionId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            log.error("Erreur fermeture session: {}", e.getMessage(), e);
            return false;
        }
    }

    public Optional<SessionCaisse> findSessionOuverte(int caisseId) {
        String sql = "SELECT * FROM sessions_caisse WHERE caisse_id=? AND statut='OUVERTE' ORDER BY date_ouverture DESC LIMIT 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, caisseId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapperSession(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur findSessionOuverte: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    public Optional<SessionCaisse> findSessionById(int sessionId) {
        String sql = "SELECT * FROM sessions_caisse WHERE id=?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapperSession(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur findSessionById: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    private SessionCaisse mapperSession(ResultSet rs) throws SQLException {
        SessionCaisse s = new SessionCaisse();
        s.setId(rs.getInt("id"));
        s.setCaisseId(rs.getInt("caisse_id"));
        s.setUtilisateurId(rs.getInt("utilisateur_id"));
        Timestamp to = rs.getTimestamp("date_ouverture");
        if (to != null) s.setDateOuverture(to.toLocalDateTime());
        Timestamp tf = rs.getTimestamp("date_fermeture");
        if (tf != null) s.setDateFermeture(tf.toLocalDateTime());
        s.setFondCaisse(rs.getBigDecimal("fond_caisse"));
        s.setTotalEspeces(rs.getBigDecimal("total_especes"));
        s.setTotalWave(rs.getBigDecimal("total_wave"));
        s.setTotalOm(rs.getBigDecimal("total_om"));
        s.setTotalFree(rs.getBigDecimal("total_free"));
        s.setTotalCredit(rs.getBigDecimal("total_credit"));
        s.setStatut(rs.getString("statut"));
        s.setObservations(rs.getString("observations"));
        return s;
    }
}
