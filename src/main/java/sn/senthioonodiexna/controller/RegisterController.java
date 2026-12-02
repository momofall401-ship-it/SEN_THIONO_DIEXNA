package sn.senthioonodiexna.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.VBox;
import sn.senthioonodiexna.model.LoginProfile;
import sn.senthioonodiexna.model.Utilisateur;
import sn.senthioonodiexna.service.AuthService;
import sn.senthioonodiexna.util.AlertUtil;
import sn.senthioonodiexna.util.ThemeManager;
import sn.senthioonodiexna.util.ViewNavigator;

public class RegisterController {

    @FXML private Button themeToggleBtn;
    @FXML private Label formTitleLabel;
    @FXML private Label formSubtitleLabel;
    @FXML private Button btnProfileCitoyen;
    @FXML private Button btnProfileAgent;
    @FXML private Button btnProfileAdmin;

    @FXML private VBox numeroIdBox;
    @FXML private TextField numeroIdField;
    @FXML private Label numeroIdHintLabel;

    @FXML private TextField prenomField;
    @FXML private TextField nomField;
    @FXML private TextField emailField;
    @FXML private TextField telephoneField;
    @FXML private PasswordField passwordField;
    @FXML private TextField passwordVisibleField;
    @FXML private Button togglePasswordBtn;
    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField confirmPasswordVisibleField;
    @FXML private Button toggleConfirmPasswordBtn;
    @FXML private Label errorLabel;
    @FXML private Button registerButton;

    private final AuthService authService = new AuthService();
    private LoginProfile selectedProfile = LoginProfile.CITOYEN;

    @FXML
    public void initialize() {
        ThemeManager.updateToggleButton(themeToggleBtn);
        if (passwordVisibleField != null && passwordField != null) {
            passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());
        }
        if (confirmPasswordVisibleField != null && confirmPasswordField != null) {
            confirmPasswordVisibleField.textProperty().bindBidirectional(confirmPasswordField.textProperty());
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

        switch (profile) {
            case CITOYEN -> {
                formTitleLabel.setText("Création de compte Citoyen");
                formSubtitleLabel.setText("Remplissez vos informations pour créer votre compte usager.");
                numeroIdBox.setVisible(false);
                numeroIdBox.setManaged(false);
                numeroIdField.clear();
                emailField.setPromptText("moussa.diop@exemple.sn");
                registerButton.setText("Créer mon compte citoyen");
            }
            case AGENT_DAF -> {
                formTitleLabel.setText("Création de compte Agent DAF");
                formSubtitleLabel.setText("Compte agent de guichet sécurisé par numéro d'identification unique.");
                numeroIdBox.setVisible(true);
                numeroIdBox.setManaged(true);
                numeroIdField.setPromptText("Ex: DAF-2026-002 ou DAF-2026-003");
                numeroIdHintLabel.setText("Saisissez le numéro d'identification unique délivré pour ce poste d'Agent DAF (ex disponibles en démo : DAF-2026-002, DAF-2026-003).");
                emailField.setPromptText("prenom.nom@senthioono.sn");
                registerButton.setText("Créer le compte Agent DAF");
            }
            case ADMIN_RESPONSABLE -> {
                formTitleLabel.setText("Création de compte Admin & Responsable");
                formSubtitleLabel.setText("Compte de supervision/administration protégé par numéro d'identification unique.");
                numeroIdBox.setVisible(true);
                numeroIdBox.setManaged(true);
                numeroIdField.setPromptText("Ex: RES-2026-002 ou ADM-2026-002");
                numeroIdHintLabel.setText("Saisissez le numéro d'identification unique délivré par l'administration (ex disponibles en démo : RES-2026-002, ADM-2026-002).");
                emailField.setPromptText("prenom.nom@senthioono.sn");
                registerButton.setText("Créer le compte Admin & Responsable");
            }
        }
    }

    private void updateProfileButton(Button btn, boolean active) {
        if (btn == null) return;
        btn.getStyleClass().remove("profile-card-active");
        if (active) {
            btn.getStyleClass().add("profile-card-active");
        }
    }

    @FXML
    public void togglePasswordVisibility() {
        toggleField(passwordField, passwordVisibleField, togglePasswordBtn);
    }

    @FXML
    public void toggleConfirmPasswordVisibility() {
        toggleField(confirmPasswordField, confirmPasswordVisibleField, toggleConfirmPasswordBtn);
    }

    private void toggleField(PasswordField hidden, TextField visible, Button btn) {
        boolean show = !visible.isVisible();
        visible.setVisible(show);
        visible.setManaged(show);
        hidden.setVisible(!show);
        hidden.setManaged(!show);

        if (show) {
            btn.setText("🙈");
            btn.setTooltip(new Tooltip("Masquer le mot de passe"));
            visible.requestFocus();
            if (visible.getText() != null) visible.positionCaret(visible.getText().length());
        } else {
            btn.setText("👁");
            btn.setTooltip(new Tooltip("Afficher le mot de passe"));
            hidden.requestFocus();
            if (hidden.getText() != null) hidden.positionCaret(hidden.getText().length());
        }
    }

    @FXML
    public void handleRegister() {
        hideError();

        String prenom = prenomField.getText();
        String nom = nomField.getText();
        String email = emailField.getText();
        String telephone = telephoneField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        String numeroId = numeroIdField.getText();

        if (password == null || !password.equals(confirmPassword)) {
            showError("Les deux mots de passe ne correspondent pas.");
            return;
        }

        try {
            Utilisateur created = authService.registerWithProfile(
                    nom, prenom, email, telephone, password, selectedProfile, numeroId
            );

            String detail = selectedProfile == LoginProfile.CITOYEN
                    ? "Votre compte citoyen a été enregistré. Vous pouvez maintenant vous connecter."
                    : "Compte « " + created.getRole().getLibelle() + " » créé avec le numéro d'identification unique : " +
                      created.getNumeroIdentification() + ".\nConservez ce numéro, il vous sera demandé à chaque connexion.";

            AlertUtil.showInfo("Compte créé avec succès", detail);

            LoginProfile target = selectedProfile;
            ViewNavigator.switchScene(
                    "/fxml/login.fxml",
                    "Sen Thioono Diexna — Connexion",
                    960, 660,
                    (LoginController ctrl) -> ctrl.setInitialProfile(target)
            );
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    public void handleGoToLogin() {
        LoginProfile target = selectedProfile;
        ViewNavigator.switchScene(
                "/fxml/login.fxml",
                "Sen Thioono Diexna — Connexion",
                960, 660,
                (LoginController ctrl) -> ctrl.setInitialProfile(target)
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

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}
