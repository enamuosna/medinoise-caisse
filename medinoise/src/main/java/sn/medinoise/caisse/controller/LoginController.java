package sn.medinoise.caisse.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.medinoise.caisse.dao.CaisseDAO;
import sn.medinoise.caisse.dao.UtilisateurDAO;
import sn.medinoise.caisse.model.Caisse;
import sn.medinoise.caisse.model.SessionCaisse;
import sn.medinoise.caisse.model.Utilisateur;
import sn.medinoise.caisse.session.SessionManager;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    @FXML private TextField tfMatricule;
    @FXML private PasswordField pfMotDePasse;
    @FXML private ComboBox<Caisse> cbCaisse;
    @FXML private Label lblErreur;

    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final CaisseDAO caisseDAO = new CaisseDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        List<Caisse> caisses = caisseDAO.findActives();
        cbCaisse.setItems(FXCollections.observableArrayList(caisses));
        if (!caisses.isEmpty()) cbCaisse.setValue(caisses.get(0));
        tfMatricule.requestFocus();
    }

    @FXML
    private void onConnexion() {
        String matricule = tfMatricule.getText().trim();
        String mdp = pfMotDePasse.getText();
        Caisse caisse = cbCaisse.getValue();

        if (matricule.isEmpty() || mdp.isEmpty()) {
            afficherErreur("Veuillez renseigner votre matricule et mot de passe.");
            return;
        }
        if (caisse == null) {
            afficherErreur("Veuillez sélectionner une caisse.");
            return;
        }

        Optional<Utilisateur> optUser = utilisateurDAO.authentifier(matricule, mdp);
        if (optUser.isEmpty()) {
            afficherErreur("Matricule ou mot de passe incorrect.");
            pfMotDePasse.clear();
            pfMotDePasse.requestFocus();
            return;
        }

        Utilisateur user = optUser.get();
        // Vérifier rôle autorisé pour la caisse
        if (user.getRole() != Utilisateur.RoleUtilisateur.CAISSIER &&
            user.getRole() != Utilisateur.RoleUtilisateur.RESPONSABLE_CAISSE &&
            user.getRole() != Utilisateur.RoleUtilisateur.ADMIN) {
            afficherErreur("Votre rôle ne permet pas l'accès à la caisse.");
            return;
        }

        // Ouvrir ou reprendre session
        Optional<SessionCaisse> sessionExistante = caisseDAO.findSessionOuverte(caisse.getId());
        int sessionId;
        if (sessionExistante.isPresent()) {
            sessionId = sessionExistante.get().getId();
            log.info("Reprise session #{} sur caisse {}", sessionId, caisse.getCode());
        } else {
            BigDecimal fondCaisse = demanderFondDeCaisse();
            sessionId = caisseDAO.ouvrirSession(caisse.getId(), user.getId(), fondCaisse);
            if (sessionId < 0) {
                afficherErreur("Impossible d'ouvrir une session caisse.");
                return;
            }
            log.info("Nouvelle session #{} ouverte sur {}", sessionId, caisse.getCode());
        }

        // Sauvegarder dans SessionManager
        SessionManager sm = SessionManager.getInstance();
        sm.setUtilisateurConnecte(user);
        sm.setCaisseCourante(caisse);
        SessionCaisse session = new SessionCaisse();
        session.setId(sessionId);
        session.setCaisseId(caisse.getId());
        session.setUtilisateurId(user.getId());
        sm.setSessionCaisse(session);

        // Ouvrir la fenêtre principale caisse
        ouvrirFenetreCaisse();
    }

    private BigDecimal demanderFondDeCaisse() {
        TextInputDialog dlg = new TextInputDialog("0");
        dlg.setTitle("Ouverture de caisse");
        dlg.setHeaderText("Fond de caisse initial");
        dlg.setContentText("Montant en FCFA :");
        dlg.getDialogPane().getStylesheets().add(
            getClass().getResource("/sn/medinoise/caisse/css/medinoise.css").toExternalForm());
        Optional<String> result = dlg.showAndWait();
        return result.map(s -> {
            try { return new BigDecimal(s.trim()); }
            catch (Exception e) { return BigDecimal.ZERO; }
        }).orElse(BigDecimal.ZERO);
    }

    private void ouvrirFenetreCaisse() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/sn/medinoise/caisse/fxml/caisse.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) tfMatricule.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("La Médinoise — " +
                SessionManager.getInstance().getCaisseCourante().getNom());
            stage.setMaximized(true);
        } catch (IOException e) {
            log.error("Erreur ouverture fenêtre caisse: {}", e.getMessage(), e);
            afficherErreur("Erreur technique: " + e.getMessage());
        }
    }

    private void afficherErreur(String message) {
        lblErreur.setText("⚠  " + message);
        lblErreur.setVisible(true);
        lblErreur.setManaged(true);
    }
}
