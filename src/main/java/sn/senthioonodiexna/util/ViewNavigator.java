package sn.senthioonodiexna.util;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.senthioonodiexna.controller.MainLayoutController;

import java.io.IOException;
import java.util.function.Consumer;

public class ViewNavigator {

    private static final Logger logger = LoggerFactory.getLogger(ViewNavigator.class);

    private static Stage primaryStage;
    private static MainLayoutController mainLayoutController;

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void setMainLayoutController(MainLayoutController controller) {
        mainLayoutController = controller;
    }

    public static MainLayoutController getMainLayoutController() {
        return mainLayoutController;
    }

    // Basculer l'ensemble de la scène avec cadrage intelligent selon le viewport de l'écran
    public static void switchScene(String fxmlPath, String title, int preferredWidth, int preferredHeight) {
        try {
            FXMLLoader loader = new FXMLLoader(ViewNavigator.class.getResource(fxmlPath));
            Parent root = loader.load();

            Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
            double screenW = visualBounds.getWidth();
            double screenH = visualBounds.getHeight();

            boolean isMainLayout = fxmlPath.contains("main_layout");
            boolean wasMaximized = primaryStage != null && primaryStage.isMaximized();

            double targetWidth;
            double targetHeight;

            if (isMainLayout) {
                // Maximiser directement sur les écrans de hauteur <= 800px (ex: 1280x720, 1366x768)
                if (screenH <= 800 || screenW <= 1366 || wasMaximized) {
                    targetWidth = screenW;
                    targetHeight = screenH;
                } else {
                    targetWidth = Math.min(preferredWidth, screenW * 0.95);
                    targetHeight = Math.min(preferredHeight, screenH * 0.92);
                }
            } else {
                // Écrans de connexion / inscription : ne jamais déborder du viewport utile
                targetWidth = Math.min(preferredWidth, Math.min(920, screenW * 0.92));
                targetHeight = Math.min(preferredHeight, Math.min(640, screenH * 0.90));
            }

            Scene scene = new Scene(root, targetWidth, targetHeight);

            // Charger CSS
            String css = ViewNavigator.class.getResource("/css/style.css") != null
                    ? ViewNavigator.class.getResource("/css/style.css").toExternalForm() : null;
            if (css != null) {
                scene.getStylesheets().add(css);
            }

            if (primaryStage != null) {
                primaryStage.setTitle(title);
                primaryStage.setScene(scene);

                if (isMainLayout && (wasMaximized || screenH <= 800 || screenW <= 1366)) {
                    primaryStage.setMaximized(true);
                } else {
                    primaryStage.setMaximized(false);
                    primaryStage.setWidth(targetWidth);
                    primaryStage.setHeight(targetHeight);
                    // Centrage parfait dans la zone utile de l'écran (hors barre des tâches Windows)
                    double x = visualBounds.getMinX() + Math.max(0, (screenW - targetWidth) / 2.0);
                    double y = visualBounds.getMinY() + Math.max(0, (screenH - targetHeight) / 2.0);
                    primaryStage.setX(x);
                    primaryStage.setY(y);
                }

                primaryStage.show();
            }

            Object controller = loader.getController();
            if (controller instanceof MainLayoutController mlc) {
                mainLayoutController = mlc;
            }
        } catch (IOException e) {
            logger.error("Erreur lors du changement de scène vers {} : ", fxmlPath, e);
            AlertUtil.showError("Erreur d'affichage", "Impossible de charger l'écran : " + e.getMessage());
        }
    }

    // Charger une sous-vue dans la zone centrale du layout principal
    public static <T> T loadContent(String fxmlPath, Consumer<T> controllerConsumer) {
        if (mainLayoutController == null) {
            logger.warn("MainLayoutController non disponible. Chargement du layout principal d'abord...");
            switchScene("/fxml/main_layout.fxml", "Sen Thioono Diexna — Gestion des démarches administratives", 1200, 750);
        }

        try {
            FXMLLoader loader = new FXMLLoader(ViewNavigator.class.getResource(fxmlPath));
            Parent content = loader.load();
            T controller = loader.getController();

            if (controllerConsumer != null && controller != null) {
                controllerConsumer.accept(controller);
            }

            if (mainLayoutController != null) {
                mainLayoutController.setContent(content);
                mainLayoutController.refreshBadge();
            }

            return controller;
        } catch (IOException e) {
            logger.error("Erreur lors du chargement de la sous-vue {} : ", fxmlPath, e);
            AlertUtil.showError("Erreur", "Impossible de charger la vue : " + e.getMessage());
            return null;
        }
    }

    public static void loadContent(String fxmlPath) {
        loadContent(fxmlPath, null);
    }
}
