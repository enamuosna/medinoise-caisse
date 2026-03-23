package sn.medinoise.caisse.dao;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.medinoise.caisse.config.DatabaseConfig;
import sn.medinoise.caisse.model.Produit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProduitDAO {

    private static final Logger log = LoggerFactory.getLogger(ProduitDAO.class);

    private static final String SELECT_BASE = """
        SELECT p.*, c.libelle AS cat_libelle,
               f.libelle AS fam_libelle, f.couleur AS fam_couleur, f.icone AS fam_icone,
               COALESCE(s.quantite, 0) AS stock_dispo
        FROM produits p
        LEFT JOIN categories c ON c.id = p.categorie_id
        LEFT JOIN familles f ON f.id = c.famille_id
        LEFT JOIN stocks s ON s.produit_id = p.id AND s.entrepot_id = 1
        """;

    public List<Produit> findActifs() {
        List<Produit> liste = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                 SELECT_BASE + " WHERE p.actif = TRUE ORDER BY f.libelle, p.designation");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) liste.add(mapper(rs));
        } catch (SQLException e) {
            log.error("Erreur findActifs produits: {}", e.getMessage(), e);
        }
        return liste;
    }

    public List<Produit> findByFamille(String familleCode) {
        List<Produit> liste = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE p.actif=TRUE AND f.code=? ORDER BY p.designation";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, familleCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapper(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur findByFamille: {}", e.getMessage(), e);
        }
        return liste;
    }

    public List<Produit> rechercherParNom(String terme) {
        List<Produit> liste = new ArrayList<>();
        String sql = SELECT_BASE + " WHERE p.actif=TRUE AND LOWER(p.designation) LIKE LOWER(?) ORDER BY p.designation";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + terme + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) liste.add(mapper(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur recherche produit: {}", e.getMessage(), e);
        }
        return liste;
    }

    public Optional<Produit> findByCodeBarre(String code) {
        String sql = SELECT_BASE + " WHERE p.code_barre = ? AND p.actif = TRUE";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapper(rs));
            }
        } catch (SQLException e) {
            log.error("Erreur findByCodeBarre: {}", e.getMessage(), e);
        }
        return Optional.empty();
    }

    private Produit mapper(ResultSet rs) throws SQLException {
        Produit p = new Produit();
        p.setId(rs.getInt("id"));
        p.setReference(rs.getString("reference"));
        p.setDesignation(rs.getString("designation"));
        p.setCategorieId(rs.getInt("categorie_id"));
        p.setCategorieLibelle(rs.getString("cat_libelle"));
        p.setFamilleLibelle(rs.getString("fam_libelle"));
        p.setFamilleCouleur(rs.getString("fam_couleur"));
        p.setFamilleIcone(rs.getString("fam_icone"));
        p.setPrixVenteTtc(rs.getBigDecimal("prix_vente_ttc"));
        p.setPrixAchatHt(rs.getBigDecimal("prix_achat_ht"));
        p.setTvaTaux(rs.getBigDecimal("tva_taux"));
        p.setUniteVente(rs.getString("unite_vente"));
        p.setStockAlerte(rs.getInt("stock_alerte"));
        p.setActif(rs.getBoolean("actif"));
        p.setDescription(rs.getString("description"));
        p.setImagePath(rs.getString("image_path"));
        p.setCodeBarre(rs.getString("code_barre"));
        p.setStockDisponible(rs.getBigDecimal("stock_dispo"));
        return p;
    }
}
