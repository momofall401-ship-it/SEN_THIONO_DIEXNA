package sn.senthioonodiexna.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import sn.senthioonodiexna.config.AppSession;
import sn.senthioonodiexna.model.Role;
import sn.senthioonodiexna.model.Utilisateur;
import sn.senthioonodiexna.service.AuthService;
import sn.senthioonodiexna.service.NotificationService;
import sn.senthioonodiexna.util.AlertUtil;
import sn.senthioonodiexna.util.ThemeManager;
import sn.senthioonodiexna.util.ViewNavigator;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class MainLayoutController implements Initializable {

    @FXML private VBox navMenuBox;
    @FXML private Label pageTitleLabel;
    @FXML private Label userNameLabel;
    @FXML private Label userRoleLabel;
    @FXML private Label notificationBadge;
    @FXML private Button themeToggleBtn;
    @FXML private Button profileNavBtn;
    @FXML private StackPane contentArea;

    private final AuthService authService = new AuthService();
    private final NotificationService notificationService = new NotificationService();

    private final List<Button> navButtons = new ArrayList<>();
    private Button currentActiveButton;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        ViewNavigator.setMainLayoutController(this);
        ThemeManager.updateToggleButton(themeToggleBtn);
        refreshUserInfo();
        buildNavigation();
        loadInitialView();
        refreshBadge();
    }

    public void setContent(Node node) {
        contentArea.getChildren().setAll(node);
    }

    public void setPageTitle(String title) {
        pageTitleLabel.setText(title);
    }

    public void refreshUserInfo() {
        Utilisateur user = AppSession.getInstance().getCurrentUser();
        if (user != null) {
            userNameLabel.setText(user.getNomComplet());
            if (user.getRole() == Role.ADMIN || user.getRole() == Role.RESPONSABLE) {
                userRoleLabel.setText("Admin & Responsable — " + user.getRole().getLibelle());
            } else if (user.getRole() == Role.AGENT) {
                userRoleLabel.setText("Agent DAF" + (user.getNomService() != null ? " — " + user.getNomService() : ""));
            } else {
                userRoleLabel.setText(user.getRole().getLibelle());
            }
        }
    }

    public void refreshBadge() {
        Utilisateur user = AppSession.getInstance().getCurrentUser();
        if (user != null) {
            int unread = notificationService.getUnreadCount(user.getId());
            if (unread > 0) {
                notificationBadge.setText(String.valueOf(unread));
                notificationBadge.setVisible(true);
                notificationBadge.setManaged(true);
            } else {
                notificationBadge.setVisible(false);
                notificationBadge.setManaged(false);
            }
        }
    }

    private void buildNavigation() {
        navMenuBox.getChildren().clear();
        navButtons.clear();

        Utilisateur user = AppSession.getInstance().getCurrentUser();
        if (user == null) return;

        Role role = user.getRole();

        if (role == Role.CITOYEN) {
            addNavButton("🏠  Accueil Citoyen", "/fxml/citizen_home.fxml", "Espace Citoyen");
            addNavButton("📋  Catalogue démarches", "/fxml/catalogue.fxml", "Catalogue des démarches");
            addNavButton("📁  Mes dossiers", "/fxml/mes_dossiers.fxml", "Mes dossiers en cours");
            addNavButton("❓  Foire aux questions", "/fxml/faq.fxml", "Foire aux questions (FAQ)");
        } else if (role == Role.AGENT) {
            addNavButton("📁  Dossiers du service", "/fxml/agent_dossiers.fxml", "Espace Agent DAF — Dossiers");
            addNavButton("📋  Catalogue démarches", "/fxml/catalogue.fxml", "Catalogue des démarches");
            addNavButton("❓  Foire aux questions", "/fxml/faq.fxml", "Foire aux questions (FAQ)");
        } else if (role == Role.RESPONSABLE || role == Role.ADMIN) {
            // Espace unifié Admin & Responsable
            addNavButton("📊  Tableau de bord", "/fxml/dashboard.fxml", "Tableau de bord — Admin & Responsable");
            addNavButton("📁  Supervision des dossiers", "/fxml/agent_dossiers.fxml", "Supervision des dossiers");
            addNavButton("📋  Catalogue démarches", "/fxml/catalogue.fxml", "Catalogue des démarches");
            addNavButton("🛠️  Gestion des démarches", "/fxml/admin_demarches.fxml", "Gestion des démarches");
            addNavButton("🏛️  Services & Ministères", "/fxml/admin_services.fxml", "Services & Ministères");
            addNavButton("👥  Gestion des comptes", "/fxml/admin_users.fxml", "Gestion des comptes");
            addNavButton("❓  Gestion de la FAQ", "/fxml/faq.fxml", "Gestion de la FAQ");
        }
    }

    private void addNavButton(String title, String fxmlPath, String pageTitle) {
        Button btn = new Button(title);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.getStyleClass().add("nav-button");

        btn.setOnAction(e -> {
            setActiveButton(btn);
            setPageTitle(pageTitle);
            ViewNavigator.loadContent(fxmlPath);
        });

        navButtons.add(btn);
        navMenuBox.getChildren().add(btn);
    }

    private void setActiveButton(Button btn) {
        if (currentActiveButton != null) {
            currentActiveButton.getStyleClass().remove("nav-button-active");
        }
        currentActiveButton = btn;
        if (currentActiveButton != null && !currentActiveButton.getStyleClass().contains("nav-button-active")) {
            currentActiveButton.getStyleClass().add("nav-button-active");
        }
    }

    private void loadInitialView() {
        if (!navButtons.isEmpty()) {
            Button first = navButtons.get(0);
            first.fire();
        }
    }

    @FXML
    public void handleToggleTheme() {
        if (contentArea.getScene() != null) {
            ThemeManager.toggleTheme(contentArea.getScene());
            ThemeManager.updateToggleButton(themeToggleBtn);
        }
    }

    @FXML
    public void handleNavNotifications() {
        setActiveButton(null);
        setPageTitle("Mes Notifications");
        ViewNavigator.loadContent("/fxml/notifications.fxml");
    }

    @FXML
    public void handleNavProfile() {
        setActiveButton(profileNavBtn);
        setPageTitle("Mon Profil Utilisateur");
        ViewNavigator.loadContent("/fxml/profile.fxml");
    }

    @FXML
    public void handleLogout() {
        boolean confirm = AlertUtil.showConfirmation(
                "Déconnexion",
                "Confirmation de déconnexion",
                "Êtes-vous sûr de vouloir vous déconnecter de votre espace ?"
        );
        if (confirm) {
            authService.logout();
            ViewNavigator.switchScene("/fxml/login.fxml", "Sen Thioono Diexna — Connexion", 960, 660);
        }
    }
}
