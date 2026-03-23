package sn.medinoise.caisse.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.medinoise.caisse.config.DatabaseConfig;
import sn.medinoise.caisse.session.SessionManager;
import sn.medinoise.caisse.util.FormatUtil;

import java.math.BigDecimal;
import java.net.URL;
import java.sql.*;
import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class RapportController implements Initializable {

    private static final Logger log = LoggerFactory.getLogger(RapportController.class);

    @FXML private Label lblDateRapport;
    @FXML private DatePicker dpDate;
    @FXML private Label lblCaTotal, lblNbTickets, lblEspeces, lblWave;
    @FXML private Label lblOm, lblFree, lblFondCaisse;
    @FXML private TableView<Map<String,Object>> tvVentes, tvTopProduits;
    @FXML private TableColumn<Map<String,Object>,String> colTicket, colHeureV,
            colClientV, colModeV, colMontantV, colStatutV;
    @FXML private TableColumn<Map<String,Object>,String> colRang, colProduitTop,
            colQteVendue, colCaProduit;

    private final SessionManager sm = SessionManager.getInstance();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        dpDate.setValue(LocalDate.now());
        configurerColonnes();
        chargerRapport(LocalDate.now());
    }

    @FXML private void onActualiser() {
        chargerRapport(dpDate.getValue() != null ? dpDate.getValue() : LocalDate.now());
    }

    @FXML private void onImprimer() {
        // TODO: export PDF
        afficherInfo("Impression PDF en cours de développement.");
    }

    @FXML private void onFermer() {
        ((Stage) lblDateRapport.getScene().getWindow()).close();
    }

    private void chargerRapport(LocalDate date) {
        lblDateRapport.setText("Rapport du " + date.format(DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy", Locale.FRENCH)));

        int caisseId = sm.getCaisseCourante() != null ? sm.getCaisseCourante().getId() : -1;

        try (Connection conn = DatabaseConfig.getConnection()) {

            // ── Agrégats journaliers
            String sqlAgg = """
                SELECT COUNT(*) as nb_tickets,
                       COALESCE(SUM(montant_ttc),0) as ca_total,
                       COALESCE(SUM(CASE WHEN mode_paiement='ESPECES' THEN montant_paye END),0) as especes,
                       COALESCE(SUM(CASE WHEN mode_paiement='WAVE' THEN montant_paye END),0) as wave,
                       COALESCE(SUM(CASE WHEN mode_paiement='ORANGE_MONEY' THEN montant_paye END),0) as om,
                       COALESCE(SUM(CASE WHEN mode_paiement='FREE_MONEY' THEN montant_paye END),0) as free
                FROM ventes WHERE statut='VALIDEE'
                  AND DATE(date_vente)=?
                  AND (? = -1 OR caisse_id=?)
                """;
            try (PreparedStatement ps = conn.prepareStatement(sqlAgg)) {
                ps.setDate(1, Date.valueOf(date));
                ps.setInt(2, caisseId); ps.setInt(3, caisseId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        lblNbTickets.setText(rs.getInt("nb_tickets") + " tickets");
                        lblCaTotal.setText(FormatUtil.fcfa(rs.getBigDecimal("ca_total")));
                        lblEspeces.setText(FormatUtil.fcfa(rs.getBigDecimal("especes")));
                        lblWave.setText(FormatUtil.fcfa(rs.getBigDecimal("wave")));
                        lblOm.setText(FormatUtil.fcfa(rs.getBigDecimal("om")));
                        lblFree.setText(FormatUtil.fcfa(rs.getBigDecimal("free")));
                    }
                }
            }

            // ── Fond de caisse de la session
            if (sm.getSessionCaisse() != null) {
                String sqlFond = "SELECT fond_caisse FROM sessions_caisse WHERE id=?";
                try (PreparedStatement ps = conn.prepareStatement(sqlFond)) {
                    ps.setInt(1, sm.getSessionCaisse().getId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) lblFondCaisse.setText(FormatUtil.fcfa(rs.getBigDecimal("fond_caisse")));
                    }
                }
            }

            // ── Liste des ventes
            String sqlVentes = """
                SELECT v.numero_ticket, v.date_vente, v.client_nom,
                       v.mode_paiement, v.montant_ttc, v.statut
                FROM ventes v
                WHERE DATE(v.date_vente)=? AND (? = -1 OR v.caisse_id=?)
                ORDER BY v.date_vente DESC
                """;
            List<Map<String,Object>> ventes = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(sqlVentes)) {
                ps.setDate(1, Date.valueOf(date));
                ps.setInt(2, caisseId); ps.setInt(3, caisseId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String,Object> row = new LinkedHashMap<>();
                        row.put("ticket", rs.getString("numero_ticket"));
                        Timestamp ts = rs.getTimestamp("date_vente");
                        row.put("heure", ts != null ? ts.toLocalDateTime()
                            .format(DateTimeFormatter.ofPattern("HH:mm:ss")) : "");
                        row.put("client", rs.getString("client_nom") != null ? rs.getString("client_nom") : "—");
                        row.put("mode", rs.getString("mode_paiement"));
                        row.put("montant", FormatUtil.fcfa(rs.getBigDecimal("montant_ttc")));
                        row.put("statut", rs.getString("statut"));
                        ventes.add(row);
                    }
                }
            }
            tvVentes.setItems(FXCollections.observableArrayList(ventes));

            // ── Top produits
            String sqlTop = """
                SELECT p.designation, SUM(lv.quantite) as qte, SUM(lv.montant_ttc) as ca
                FROM lignes_vente lv
                JOIN produits p ON p.id = lv.produit_id
                JOIN ventes v ON v.id = lv.vente_id
                WHERE v.statut='VALIDEE' AND DATE(v.date_vente)=?
                  AND (? = -1 OR v.caisse_id=?)
                GROUP BY p.designation
                ORDER BY ca DESC LIMIT 10
                """;
            List<Map<String,Object>> tops = new ArrayList<>();
            int rang = 1;
            try (PreparedStatement ps = conn.prepareStatement(sqlTop)) {
                ps.setDate(1, Date.valueOf(date));
                ps.setInt(2, caisseId); ps.setInt(3, caisseId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Map<String,Object> row = new LinkedHashMap<>();
                        row.put("rang", String.valueOf(rang++));
                        row.put("produit", rs.getString("designation"));
                        row.put("qte", rs.getBigDecimal("qte").toPlainString());
                        row.put("ca", FormatUtil.fcfa(rs.getBigDecimal("ca")));
                        tops.add(row);
                    }
                }
            }
            tvTopProduits.setItems(FXCollections.observableArrayList(tops));

        } catch (SQLException e) {
            log.error("Erreur chargement rapport: {}", e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    private void configurerColonnes() {
        colTicket.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("ticket")));
        colHeureV.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("heure")));
        colClientV.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("client")));
        colModeV.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("mode")));
        colMontantV.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("montant")));
        colStatutV.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("statut")));

        colRang.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("rang")));
        colProduitTop.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("produit")));
        colQteVendue.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("qte")));
        colCaProduit.setCellValueFactory(c ->
            new javafx.beans.property.SimpleStringProperty((String) c.getValue().get("ca")));
    }

    private void afficherInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null); a.setContentText(msg); a.showAndWait();
    }
}
