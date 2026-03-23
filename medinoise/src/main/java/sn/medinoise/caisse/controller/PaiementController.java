package sn.medinoise.caisse.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.medinoise.caisse.model.Vente;
import sn.medinoise.caisse.model.Vente.ModePaiement;
import sn.medinoise.caisse.util.FormatUtil;

import java.math.BigDecimal;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.Consumer;

public class PaiementController implements Initializable {

    private static final Logger log = LoggerFactory.getLogger(PaiementController.class);

    @FXML private Label lblMontantDu;
    @FXML private Button btnEspeces, btnWave, btnOrangeMoney, btnFreeMoney, btnCredit;
    @FXML private HBox hbxRefMobile;
    @FXML private TextField tfReference, tfMontantPaye;
    @FXML private Label lblMonnaie;
    @FXML private Button btnValider;

    private Vente vente;
    private Stage stage;
    private Consumer<Vente> onValidation;
    private ModePaiement modeCourant = ModePaiement.ESPECES;

    @Override
    public void initialize(URL url, ResourceBundle rb) {}

    public void initialiser(Vente vente, Stage stage, Consumer<Vente> onValidation) {
        this.vente = vente;
        this.stage = stage;
        this.onValidation = onValidation;

        lblMontantDu.setText(FormatUtil.fcfa(vente.getMontantTtc()));
        selectionnerMode(ModePaiement.ESPECES, btnEspeces);
        tfMontantPaye.requestFocus();
    }

    // ── Sélection mode de paiement ──────────────────────────────
    @FXML private void onSelectMode(javafx.event.ActionEvent e) {
        Button src = (Button) e.getSource();
        if (src == btnEspeces)      selectionnerMode(ModePaiement.ESPECES, src);
        else if (src == btnWave)    selectionnerMode(ModePaiement.WAVE, src);
        else if (src == btnOrangeMoney) selectionnerMode(ModePaiement.ORANGE_MONEY, src);
        else if (src == btnFreeMoney)   selectionnerMode(ModePaiement.FREE_MONEY, src);
        else if (src == btnCredit)  selectionnerMode(ModePaiement.CREDIT, src);
    }

    private void selectionnerMode(ModePaiement mode, Button btn) {
        modeCourant = mode;

        // Retirer sélection précédente
        retirerActif(btnEspeces, "btn-especes-actif");
        retirerActif(btnWave, "btn-wave-actif");
        retirerActif(btnOrangeMoney, "btn-om-actif");
        retirerActif(btnFreeMoney, "btn-free-actif");
        retirerActif(btnCredit, "btn-credit-actif");

        // Appliquer actif
        String suffix = switch (mode) {
            case ESPECES -> "btn-especes-actif";
            case WAVE -> "btn-wave-actif";
            case ORANGE_MONEY -> "btn-om-actif";
            case FREE_MONEY -> "btn-free-actif";
            case CREDIT -> "btn-credit-actif";
            default -> "btn-especes-actif";
        };
        if (btn != null) btn.getStyleClass().add(suffix);

        // Champ référence mobile visible pour paiements mobiles
        boolean isMobile = mode == ModePaiement.WAVE ||
                           mode == ModePaiement.ORANGE_MONEY ||
                           mode == ModePaiement.FREE_MONEY;
        hbxRefMobile.setVisible(isMobile);
        hbxRefMobile.setManaged(isMobile);

        // Pré-remplir montant exact
        if (mode != ModePaiement.ESPECES) {
            tfMontantPaye.setText(vente.getMontantTtc().toPlainString());
            calculerMonnaie();
        } else {
            tfMontantPaye.clear();
            lblMonnaie.setText("0 FCFA");
        }
        tfMontantPaye.requestFocus();
    }

    private void retirerActif(Button btn, String cls) {
        btn.getStyleClass().remove(cls);
    }

    // ── Clavier numérique ───────────────────────────────────────
    @FXML private void onNumpad(javafx.event.ActionEvent e) {
        String touche = ((Button) e.getSource()).getText();
        String actuel = tfMontantPaye.getText();
        if ("000".equals(touche)) {
            tfMontantPaye.setText(actuel + "000");
        } else {
            tfMontantPaye.setText(actuel + touche);
        }
        calculerMonnaie();
    }

    @FXML private void onNumpadEff() {
        String s = tfMontantPaye.getText();
        if (!s.isEmpty()) {
            tfMontantPaye.setText(s.substring(0, s.length() - 1));
            calculerMonnaie();
        }
    }

    @FXML private void onMontantExact() {
        tfMontantPaye.setText(vente.getMontantTtc().toPlainString());
        calculerMonnaie();
    }

    @FXML private void onMontantPayeChange() {
        calculerMonnaie();
    }

    private void calculerMonnaie() {
        try {
            String s = tfMontantPaye.getText().trim();
            if (s.isEmpty()) { lblMonnaie.setText("0 FCFA"); return; }
            BigDecimal paye = new BigDecimal(s);
            BigDecimal rendu = paye.subtract(vente.getMontantTtc());
            if (rendu.compareTo(BigDecimal.ZERO) >= 0) {
                lblMonnaie.setText(FormatUtil.fcfa(rendu));
                lblMonnaie.setStyle("-fx-font-size:22px; -fx-font-weight:bold; -fx-text-fill:#2E7D32;" +
                                    " -fx-background-color:#E8F5E9; -fx-background-radius:10; -fx-padding:10 20;");
                btnValider.setDisable(false);
            } else {
                lblMonnaie.setText("Insuffisant: " + FormatUtil.fcfa(rendu.abs()) + " manquant");
                lblMonnaie.setStyle("-fx-font-size:16px; -fx-font-weight:bold; -fx-text-fill:#C62828;" +
                                    " -fx-background-color:#FFEBEE; -fx-background-radius:10; -fx-padding:10 20;");
                btnValider.setDisable(modeCourant == ModePaiement.ESPECES);
            }
        } catch (NumberFormatException e) {
            lblMonnaie.setText("Montant invalide");
            btnValider.setDisable(true);
        }
    }

    // ── Validation ──────────────────────────────────────────────
    @FXML private void onValider() {
        try {
            BigDecimal paye = new BigDecimal(tfMontantPaye.getText().trim());
            vente.setMontantPaye(paye);
            vente.setModePaiement(modeCourant);
            vente.setReferencePaiement(tfReference.getText().trim());
            vente.setStatut(Vente.StatutVente.VALIDEE);

            if (onValidation != null) onValidation.accept(vente);
            stage.close();
        } catch (NumberFormatException e) {
            afficherAlerte("Montant invalide. Veuillez saisir un montant correct.");
        }
    }

    @FXML private void onAnnuler() {
        stage.close();
    }

    private void afficherAlerte(String msg) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle("Attention");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
