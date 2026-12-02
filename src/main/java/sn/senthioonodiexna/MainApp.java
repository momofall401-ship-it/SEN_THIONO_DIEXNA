package sn.senthioonodiexna;

import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.senthioonodiexna.config.AppSession;
import sn.senthioonodiexna.config.DatabaseConfig;
import sn.senthioonodiexna.service.AuthService;
import sn.senthioonodiexna.util.ViewNavigator;

public class MainApp extends Application {

    private static final Logger logger = LoggerFactory.getLogger(MainApp.class);

    @Override
    public void init() throws Exception {
        super.init();
        logger.info("Démarrage de l'application SEN THIOONO DIEXNA...");
        try {
            DatabaseConfig.initialize();
        } catch (Exception e) {
            logger.error("Avertissement lors de l'initialisation de la base de données : ", e);
        }

        // Libération fiable de la session active en cas d'arrêt JVM (fermeture système, Ctrl+C)
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            if (AppSession.getInstance().isLoggedIn()) {
                try {
                    new AuthService().logout();
                } catch (Exception ignored) {
                }
            }
            DatabaseConfig.close();
        }, "AppShutdownHook"));
    }

    @Override
    public void start(Stage primaryStage) {
        ViewNavigator.setPrimaryStage(primaryStage);

        Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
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

        // Ouverture sur la véritable page d'accueil moderne
        ViewNavigator.switchScene(
                "/fxml/home_shell.fxml",
                "Sen Thioono Diexna — Plateforme d'accompagnement des démarches administratives",
                1220, 760
        );
    }

    @Override
    public void stop() throws Exception {
        super.stop();
        logger.info("Arrêt de l'application. Libération de la session et fermeture des ressources...");
        if (AppSession.getInstance().isLoggedIn()) {
            new AuthService().logout();
        }
        DatabaseConfig.close();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
