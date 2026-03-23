package sn.medinoise.caisse;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.medinoise.caisse.config.DatabaseConfig;

/**
 * ╔══════════════════════════════════════════════════════╗
 * ║  LA MÉDINOISE — Application de Caisse Multi-Postes   ║
 * ║  Boulangerie · Pâtisserie · Dakar, Sénégal           ║
 * ║  Version 1.0.0 — 2024                                ║
 * ╚══════════════════════════════════════════════════════╝
 */
public class MainApp extends Application {

    private static final Logger log = LoggerFactory.getLogger(MainApp.class);

    @Override
    public void start(Stage primaryStage) throws Exception {
        log.info("Démarrage La Médinoise — Application Caisse v1.0.0");

        // Test connexion DB
        if (!DatabaseConfig.testerConnexion()) {
            javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                javafx.scene.control.Alert.AlertType.ERROR);
            alert.setTitle("Erreur de connexion");
            alert.setHeaderText("Impossible de se connecter à la base de données");
            alert.setContentText(
                "Vérifiez que PostgreSQL est démarré et que la base 'medinoise_db' existe.\n\n" +
                "Configuration par défaut :\n" +
                "  Hôte : localhost:5432\n" +
                "  Base : medinoise_db\n" +
                "  User : postgres / postgres\n\n" +
                "Modifiez /src/main/resources/db.properties si nécessaire.");
            alert.showAndWait();
            System.exit(1);
        }

        FXMLLoader loader = new FXMLLoader(
            getClass().getResource("/sn/medinoise/caisse/fxml/login.fxml"));
        Scene scene = new Scene(loader.load(), 900, 620);

        primaryStage.setTitle("La Médinoise — Connexion");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.centerOnScreen();

        // Icône (optionnelle — à déposer dans resources)
        try {
            primaryStage.getIcons().add(
                new Image(getClass().getResourceAsStream("/sn/medinoise/caisse/images/icon.png")));
        } catch (Exception ignored) {}

        primaryStage.setOnCloseRequest(e -> {
            DatabaseConfig.fermer();
            log.info("Application fermée.");
        });

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
