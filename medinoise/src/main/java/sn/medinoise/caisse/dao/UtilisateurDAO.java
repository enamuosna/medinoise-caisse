package sn.medinoise.caisse.dao;

import org.mindrot.jbcrypt.BCrypt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.medinoise.caisse.config.DatabaseConfig;
import sn.medinoise.caisse.model.Utilisateur;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UtilisateurDAO {

    private static final Logger log = LoggerFactory.getLogger(UtilisateurDAO.class);

    public Optional<Utilisateur> authentifier(String matricule, String motDePasse) {
        String sql = "SELECT * FROM utilisateurs WHERE matricule = ? AND actif = TRUE";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, matricule);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hash = rs.getString("mot_de_passe");
                    if (BCrypt.checkpw(motDePasse, hash)) {
                        return Optional.of(mapper(rs));
                    }
                }
            }
        } catch (SQLException e) {
            log.error("Erreur authentification: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    public List<Utilisateur> findAll() {
        List<Utilisateur> liste = new ArrayList<>();
        String sql = "SELECT * FROM utilisateurs ORDER BY nom, prenom";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(mapper(rs));
        } catch (SQLException e) {
            log.error("Erreur findAll utilisateurs: {}", e.getMessage(), e);
        }
        return liste;
    }

    public Optional<Utilisateur> findById(int id) {
        String sql = "SELECT * FROM utilisateurs WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapper(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur findById utilisateur: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    public int sauvegarder(Utilisateur u) {
        String sql = """
            INSERT INTO utilisateurs (matricule, nom, prenom, email, telephone, mot_de_passe, role, actif)
            VALUES (?,?,?,?,?,?,?::role_utilisateur,?)
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getMatricule());
            ps.setString(2, u.getNom());
            ps.setString(3, u.getPrenom());
            ps.setString(4, u.getEmail());
            ps.setString(5, u.getTelephone());
            ps.setString(6, BCrypt.hashpw(u.getMotDePasse(), BCrypt.gensalt(10)));
            ps.setString(7, u.getRole().name());
            ps.setBoolean(8, u.isActif());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            log.error("Erreur sauvegarde utilisateur: {}", e.getMessage(), e);
        }
        return -1;
    }

    private Utilisateur mapper(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt("id"));
        u.setMatricule(rs.getString("matricule"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        u.setTelephone(rs.getString("telephone"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setRole(Utilisateur.RoleUtilisateur.valueOf(rs.getString("role")));
        u.setActif(rs.getBoolean("actif"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) u.setCreatedAt(ts.toLocalDateTime());
        return u;
    }
}
