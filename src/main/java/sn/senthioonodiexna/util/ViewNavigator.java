package sn.senthioonodiexna.util;

import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.senthioonodiexna.config.AppSession;
import sn.senthioonodiexna.controller.HomeShellController;
import sn.senthioonodiexna.controller.MainLayoutController;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

public class ViewNavigator {

    private static final Logger logger = LoggerFactory.getLogger(ViewNavigator.class);
    private static final Set<String> PUBLIC_VIEWS = Set.of(
            "/fxml/home_shell.fxml",
            "/fxml/home.fxml",
            "/fxml/faq.fxml",
            "/fxml/login.fxml",
            "/fxml/register.fxml"
    );

    private static Stage primaryStage;
    private static MainLayoutController mainLayoutController;
    private static HomeShellController homeShellController;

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

    public static void setHomeShellController(HomeShellController controller) {
        homeShellController = controller;
    }

    public static HomeShellController getHomeShellController() {
        return homeShellController;
    }

    public static boolean isPublicView(String fxmlPath) {
        return fxmlPath != null && PUBLIC_VIEWS.contains(fxmlPath.trim());
    }

    public static void promptAccountRequired(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        AlertUtil.prepareDialog(alert);
        alert.setTitle("Compte requis");
        alert.setHeaderText("Connexion requise pour consulter le catalogue");
        alert.setContentText(message != null && !message.isBlank()
                ? message
                : "Vous devez disposer d'un compte et être connecté pour consulter le catalogue des démarches et leurs fiches détaillées.");

        ButtonType btnLogin = new ButtonType("Se connecter");
        ButtonType btnRegister = new ButtonType("Créer un compte");
        ButtonType btnCancel = new ButtonType("Fermer", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(btnLogin, btnRegister, btnCancel);

        Optional<ButtonType> choice = alert.showAndWait();
        if (choice.isPresent()) {
            if (choice.get() == btnLogin) {
                switchScene("/fxml/login.fxml", "Sen Thioono Diexna — Connexion", 960, 660);
            } else if (choice.get() == btnRegister) {
                switchScene("/fxml/register.fxml", "Sen Thioono Diexna — Inscription", 960, 680);
            }
        }
    }

    // Basculer l'ensemble de la scène avec cadrage viewport, thème actif et fondu doux
    public static void switchScene(String fxmlPath, String title, int preferredWidth, int preferredHeight) {
        switchScene(fxmlPath, title, preferredWidth, preferredHeight, null);
    }

    public static <T> void switchScene(String fxmlPath, String title, int preferredWidth, int preferredHeight, Consumer<T> controllerConsumer) {
        if (!AppSession.getInstance().isLoggedIn() && !isPublicView(fxmlPath)) {
            promptAccountRequired("Vous devez posséder un compte et être connecté pour accéder au catalogue ou à l'espace personnel.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(ViewNavigator.class.getResource(fxmlPath));
            Parent root = loader.load();
            T loadedController = loader.getController();
            if (controllerConsumer != null && loadedController != null) {
                controllerConsumer.accept(loadedController);
            }

            Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
            double screenW = visualBounds.getWidth();
            double screenH = visualBounds.getHeight();

            boolean isFullWorkspace = fxmlPath.contains("main_layout") || fxmlPath.contains("home_shell");
            boolean wasMaximized = primaryStage != null && primaryStage.isMaximized();

            double targetWidth;
            double targetHeight;

            if (isFullWorkspace) {
                if (screenH <= 800 || screenW <= 1366 || wasMaximized) {
                    targetWidth = screenW;
                    targetHeight = screenH;
                } else {
                    targetWidth = Math.min(preferredWidth, screenW * 0.95);
                    targetHeight = Math.min(preferredHeight, screenH * 0.92);
                }
            } else {
                targetWidth = Math.min(preferredWidth, Math.min(960, screenW * 0.94));
                targetHeight = Math.min(preferredHeight, Math.min(680, screenH * 0.92));
            }

            Scene scene = new Scene(root, targetWidth, targetHeight);
            ThemeManager.applyTheme(scene);

            if (primaryStage != null) {
                primaryStage.setTitle(title);
                primaryStage.setScene(scene);

                if (isFullWorkspace && (wasMaximized || screenH <= 800 || screenW <= 1366)) {
                    primaryStage.setMaximized(true);
                } else {
                    primaryStage.setMaximized(false);
                    primaryStage.setWidth(targetWidth);
                    primaryStage.setHeight(targetHeight);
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
                homeShellController = null;
            } else if (controller instanceof HomeShellController hsc) {
                homeShellController = hsc;
                mainLayoutController = null;
            } else {
                mainLayoutController = null;
                homeShellController = null;
            }

            TransitionUtil.animateSceneEnter(root);
        } catch (IOException e) {
            logger.error("Erreur lors du changement de scène vers {} : ", fxmlPath, e);
            AlertUtil.showError("Erreur d'affichage", "Impossible de charger l'écran : " + e.getMessage());
        }
    }

    // Charger une sous-vue dans la zone centrale (espace connecté ou espace public d'accueil)
    public static <T> T loadContent(String fxmlPath, Consumer<T> controllerConsumer) {
        boolean isLoggedIn = AppSession.getInstance().isLoggedIn();
        if (!isLoggedIn && !isPublicView(fxmlPath)) {
            promptAccountRequired("Vous devez posséder un compte et être connecté pour consulter le catalogue des démarches.");
            return null;
        }

        if (isLoggedIn && mainLayoutController == null) {
            switchScene("/fxml/main_layout.fxml", "Sen Thioono Diexna — Espace de travail", 1220, 760);
        } else if (!isLoggedIn && homeShellController == null) {
            switchScene("/fxml/home_shell.fxml", "Sen Thioono Diexna — Accueil", 1220, 760);
        }

        try {
            FXMLLoader loader = new FXMLLoader(ViewNavigator.class.getResource(fxmlPath));
            Parent content = loader.load();
            T controller = loader.getController();

            if (controllerConsumer != null && controller != null) {
                controllerConsumer.accept(controller);
            }

            if (isLoggedIn && mainLayoutController != null) {
                mainLayoutController.setContent(content);
                mainLayoutController.refreshBadge();
            } else if (homeShellController != null) {
                homeShellController.setContent(content, fxmlPath);
            }

            TransitionUtil.animateContentEnter(content);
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
