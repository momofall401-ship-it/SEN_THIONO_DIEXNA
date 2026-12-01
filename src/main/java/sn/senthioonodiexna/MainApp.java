package sn.senthioonodiexna;

import javafx.application.Application;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.senthioonodiexna.config.DatabaseConfig;
import sn.senthioonodiexna.util.ViewNavigator;

public class MainApp extends Application {

    private static final Logger logger = LoggerFactory.getLogger(MainApp.class);

    @Override
    public void init() throws Exception {
        super.init();
        logger.info("Démarrage de l'application SEN THIOONO DIEXNA...");
        // Initialisation de la base de données et du pool HikariCP
        try {
            DatabaseConfig.initialize();
        } catch (Exception e) {
            logger.error("Avertissement lors de l'initialisation de la base de données : ", e);
        }
    }

    @Override
    public void start(Stage primaryStage) {
        ViewNavigator.setPrimaryStage(primaryStage);

        // Adaptation dynamique des dimensions minimales au viewport de l'écran
        javafx.geometry.Rectangle2D visualBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        primaryStage.setMinWidth(Math.min(780, visualBounds.getWidth() * 0.70));
        primaryStage.setMinHeight(Math.min(520, visualBounds.getHeight() * 0.75));

        try {
            var iconStream = MainApp.class.getResourceAsStream("/images/logo.png");
            if (iconStream != null) {
                primaryStage.getIcons().add(new javafx.scene.image.Image(iconStream));
            }
        } catch (Exception e) {
            logger.warn("Impossible de charger l'icône de l'application : {}", e.getMessage());
        }

        ViewNavigator.switchScene(
                "/fxml/login.fxml",
                "Sen Thioono Diexna — Accompagnement des démarches administratives",
                950, 700
        );
    }

    @Override
    public void stop() throws Exception {
        super.stop();
        logger.info("Arrêt de l'application. Fermeture des ressources...");
        DatabaseConfig.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
