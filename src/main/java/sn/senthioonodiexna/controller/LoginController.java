package sn.senthioonodiexna.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.senthioonodiexna.model.LoginProfile;
import sn.senthioonodiexna.model.Utilisateur;
import sn.senthioonodiexna.service.AuthService;
import sn.senthioonodiexna.util.AlertUtil;
import sn.senthioonodiexna.util.ThemeManager;
import sn.senthioonodiexna.util.ViewNavigator;

public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    @FXML private Button themeToggleBtn;
    @FXML private Button btnProfileCitoyen;
    @FXML private Button btnProfileAgent;
    @FXML private Button btnProfileAdmin;
    @FXML private Label profileHintLabel;
    @FXML private Label emailPromptLabel;

    @FXML private TextField emailField;
    @FXML private VBox numeroIdBox;
    @FXML private TextField numeroIdField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordVisibleField;
    @FXML private Button togglePasswordBtn;
    @FXML private Label errorLabel;
    @FXML private Label registerPromptLabel;
    @FXML private Hyperlink registerLink;
    @FXML private HBox demoButtonsBox;

    private final AuthService authService = new AuthService();
    private LoginProfile selectedProfile = LoginProfile.CITOYEN;

    @FXML
    public void initialize() {
        ThemeManager.updateToggleButton(themeToggleBtn);
        if (passwordVisibleField != null && passwordField != null) {
            passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());
        }
        applyProfileSelection(LoginProfile.CITOYEN);
    }

    public void setInitialProfile(LoginProfile profile) {
        if (profile != null) {
            applyProfileSelection(profile);
        }
    }

    @FXML
    public void selectCitoyenProfile() {
        applyProfileSelection(LoginProfile.CITOYEN);
    }

    @FXML
    public void selectAgentProfile() {
        applyProfileSelection(LoginProfile.AGENT_DAF);
    }

    @FXML
    public void selectAdminProfile() {
        applyProfileSelection(LoginProfile.ADMIN_RESPONSABLE);
    }

    private void applyProfileSelection(LoginProfile profile) {
        this.selectedProfile = profile;
        hideError();

        updateProfileButton(btnProfileCitoyen, profile == LoginProfile.CITOYEN);
        updateProfileButton(btnProfileAgent, profile == LoginProfile.AGENT_DAF);
        updateProfileButton(btnProfileAdmin, profile == LoginProfile.ADMIN_RESPONSABLE);

        profileHintLabel.setText(profile.getDescription());

        switch (profile) {
            case CITOYEN -> {
                emailPromptLabel.setText("Adresse e-mail Citoyen");
                emailField.setPromptText("citoyen@gmail.com");
                numeroIdBox.setVisible(false);
                numeroIdBox.setManaged(false);
                numeroIdField.clear();
                registerPromptLabel.setText("Pas encore de compte citoyen ?");
                registerLink.setText("Créer un compte citoyen");
            }
            case AGENT_DAF -> {
                emailPromptLabel.setText("Identifiant / E-mail Agent DAF");
                emailField.setPromptText("agent.daf@senthioono.sn");
                numeroIdBox.setVisible(true);
                numeroIdBox.setManaged(true);
                numeroIdField.setPromptText("Ex: DAF-2026-001");
                registerPromptLabel.setText("Nouvel agent habilité ?");
                registerLink.setText("Créer un compte Agent DAF");
            }
            case ADMIN_RESPONSABLE -> {
                emailPromptLabel.setText("Identifiant / E-mail Admin & Responsable");
                emailField.setPromptText("admin@senthioono.sn");
                numeroIdBox.setVisible(true);
                numeroIdBox.setManaged(true);
                numeroIdField.setPromptText("Ex: ADM-2026-001 ou RES-2026-001");
                registerPromptLabel.setText("Nouveau responsable habilité ?");
                registerLink.setText("Créer un compte Admin & Responsable");
            }
        }

        rebuildDemoButtons();
    }

    private void updateProfileButton(Button btn, boolean active) {
        if (btn == null) return;
        btn.getStyleClass().remove("profile-card-active");
        if (active) {
            btn.getStyleClass().add("profile-card-active");
        }
    }

    private void rebuildDemoButtons() {
        demoButtonsBox.getChildren().clear();
        switch (selectedProfile) {
            case CITOYEN -> {
                addDemoButton("Citoyen 1 (Ousmane)", "citoyen@gmail.com", "Citoyen@2026", null);
                addDemoButton("Citoyen 2 (Mariama)", "citoyen2@gmail.com", "Citoyen@2026", null);
            }
            case AGENT_DAF -> {
                addDemoButton("Agent DAF", "agent.daf@senthioono.sn", "Agent@2026", "DAF-2026-001");
                addDemoButton("Agent DPAF", "agent.dpaf@senthioono.sn", "Agent@2026", "DPAF-2026-001");
            }
            case ADMIN_RESPONSABLE -> {
                addDemoButton("Administrateur", "admin@senthioono.sn", "Admin@2026", "ADM-2026-001");
                addDemoButton("Responsable", "responsable.dpaf@senthioono.sn", "Pass@2026", "RES-2026-001");
            }
        }
    }

    private void addDemoButton(String label, String email, String pass, String numeroId) {
        Button b = new Button(label);
        b.getStyleClass().add("btn-secondary");
        b.setStyle("-fx-font-size: 11px; -fx-padding: 5px 10px;");
        b.setOnAction(e -> {
            emailField.setText(email);
            passwordField.setText(pass);
            if (numeroId != null) {
                numeroIdField.setText(numeroId);
            } else {
                numeroIdField.clear();
            }
            hideError();
        });
        demoButtonsBox.getChildren().add(b);
    }

    @FXML
    public void togglePasswordVisibility() {
        boolean showPassword = !passwordVisibleField.isVisible();
        passwordVisibleField.setVisible(showPassword);
        passwordVisibleField.setManaged(showPassword);
        passwordField.setVisible(!showPassword);
        passwordField.setManaged(!showPassword);

        if (showPassword) {
            togglePasswordBtn.setText("🙈");
            togglePasswordBtn.setTooltip(new Tooltip("Masquer le mot de passe"));
            passwordVisibleField.requestFocus();
            if (passwordVisibleField.getText() != null) {
                passwordVisibleField.positionCaret(passwordVisibleField.getText().length());
            }
        } else {
            togglePasswordBtn.setText("👁");
            togglePasswordBtn.setTooltip(new Tooltip("Afficher le mot de passe"));
            passwordField.requestFocus();
            if (passwordField.getText() != null) {
                passwordField.positionCaret(passwordField.getText().length());
            }
        }
    }

    @FXML
    public void handleLogin() {
        hideError();

        String email = emailField.getText();
        String password = passwordField.getText();
        String numeroId = numeroIdField.getText();

        try {
            Utilisateur user = authService.login(email, password, selectedProfile, numeroId);
            logger.info("Connexion réussie : {} (rôle réel={}, profil={})",
                    user.getEmail(), user.getRole(), selectedProfile);

            String espaceTitle = switch (selectedProfile) {
                case CITOYEN -> "Espace Citoyen";
                case AGENT_DAF -> "Espace Agent DAF";
                case ADMIN_RESPONSABLE -> "Espace Admin & Responsable";
            };

            ViewNavigator.switchScene(
                    "/fxml/main_layout.fxml",
                    "Sen Thioono Diexna — " + espaceTitle,
                    1220, 760
            );
        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        }
    }

    @FXML
    public void handleForgotPassword() {
        AlertUtil.showInfo(
                "Assistance mot de passe oublié",
                "Pour des raisons de sécurité, la réinitialisation du mot de passe est effectuée par vérification d'identité :\n\n" +
                "• Citoyens : contactez le support administratif (admin@senthioono.sn) avec votre adresse e-mail et votre numéro de téléphone.\n" +
                "• Agents DAF & Responsables : rapprochez-vous de l'administrateur système muni de votre numéro d'identification unique."
        );
    }

    @FXML
    public void handleGoToRegister() {
        LoginProfile target = selectedProfile;
        ViewNavigator.switchScene(
                "/fxml/register.fxml",
                "Sen Thioono Diexna — Création de compte",
                980, 700,
                (RegisterController ctrl) -> ctrl.setInitialProfile(target)
        );
    }

    @FXML
    public void handleGoToHome() {
        ViewNavigator.switchScene("/fxml/home_shell.fxml", "Sen Thioono Diexna — Accueil", 1220, 760);
    }

    @FXML
    public void handleToggleTheme() {
        if (emailField.getScene() != null) {
            ThemeManager.toggleTheme(emailField.getScene());
            ThemeManager.updateToggleButton(themeToggleBtn);
        }
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}
