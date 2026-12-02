package sn.senthioonodiexna.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import sn.senthioonodiexna.config.AppSession;
import sn.senthioonodiexna.util.AlertUtil;
import sn.senthioonodiexna.util.ThemeManager;
import sn.senthioonodiexna.util.TransitionUtil;
import sn.senthioonodiexna.util.ViewNavigator;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class HomeShellController implements Initializable {

    @FXML private Button navHomeBtn;
    @FXML private Button navFaqBtn;
    @FXML private Button themeToggleBtn;
    @FXML private StackPane publicContentArea;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        ViewNavigator.setHomeShellController(this);
        ThemeManager.updateToggleButton(themeToggleBtn);
        loadView("/fxml/home.fxml");
    }

    public void setContent(Node node, String fxmlPath) {
        publicContentArea.getChildren().setAll(node);
        updateActiveNav(fxmlPath);
    }

    public void loadView(String fxmlPath) {
        if (!AppSession.getInstance().isLoggedIn() && !ViewNavigator.isPublicView(fxmlPath)) {
            ViewNavigator.promptAccountRequired("Vous devez posséder un compte et être connecté pour consulter le catalogue des démarches.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();
            setContent(view, fxmlPath);
            TransitionUtil.animateContentEnter(view);
        } catch (IOException e) {
            AlertUtil.showError("Erreur d'affichage", "Impossible de charger la page : " + e.getMessage());
        }
    }

    private void updateActiveNav(String fxmlPath) {
        setNavStyle(navHomeBtn, fxmlPath != null && fxmlPath.contains("home.fxml"));
        setNavStyle(navFaqBtn, fxmlPath != null && fxmlPath.contains("faq"));
    }

    private void setNavStyle(Button btn, boolean active) {
        if (btn == null) return;
        btn.getStyleClass().removeAll("btn-primary", "btn-secondary");
        btn.getStyleClass().add(active ? "btn-primary" : "btn-secondary");
    }

    @FXML
    public void handleNavHome() {
        loadView("/fxml/home.fxml");
    }

    @FXML
    public void handleNavFaq() {
        loadView("/fxml/faq.fxml");
    }

    @FXML
    public void handleToggleTheme() {
        if (publicContentArea.getScene() != null) {
            ThemeManager.toggleTheme(publicContentArea.getScene());
            ThemeManager.updateToggleButton(themeToggleBtn);
        }
    }

    @FXML
    public void handleGoToLogin() {
        ViewNavigator.switchScene("/fxml/login.fxml", "Sen Thioono Diexna — Connexion", 960, 660);
    }

    @FXML
    public void handleGoToRegister() {
        ViewNavigator.switchScene("/fxml/register.fxml", "Sen Thioono Diexna — Inscription Citoyen", 960, 680);
    }
}
