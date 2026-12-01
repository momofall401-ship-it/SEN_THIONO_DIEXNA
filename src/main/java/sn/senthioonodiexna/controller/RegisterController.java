package sn.senthioonodiexna.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import sn.senthioonodiexna.service.AuthService;
import sn.senthioonodiexna.util.AlertUtil;
import sn.senthioonodiexna.util.ViewNavigator;

public class RegisterController {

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

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        if (passwordVisibleField != null && passwordField != null) {
            passwordVisibleField.textProperty().bindBidirectional(passwordField.textProperty());
        }
        if (confirmPasswordVisibleField != null && confirmPasswordField != null) {
            confirmPasswordVisibleField.textProperty().bindBidirectional(confirmPasswordField.textProperty());
        }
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
    public void toggleConfirmPasswordVisibility() {
        boolean showPassword = !confirmPasswordVisibleField.isVisible();
        confirmPasswordVisibleField.setVisible(showPassword);
        confirmPasswordVisibleField.setManaged(showPassword);
        confirmPasswordField.setVisible(!showPassword);
        confirmPasswordField.setManaged(!showPassword);

        if (showPassword) {
            toggleConfirmPasswordBtn.setText("🙈");
            toggleConfirmPasswordBtn.setTooltip(new Tooltip("Masquer le mot de passe"));
            confirmPasswordVisibleField.requestFocus();
            if (confirmPasswordVisibleField.getText() != null) {
                confirmPasswordVisibleField.positionCaret(confirmPasswordVisibleField.getText().length());
            }
        } else {
            toggleConfirmPasswordBtn.setText("👁");
            toggleConfirmPasswordBtn.setTooltip(new Tooltip("Afficher le mot de passe"));
            confirmPasswordField.requestFocus();
            if (confirmPasswordField.getText() != null) {
                confirmPasswordField.positionCaret(confirmPasswordField.getText().length());
            }
        }
    }

    @FXML
    public void handleRegister() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        String prenom = prenomField.getText();
        String nom = nomField.getText();
        String email = emailField.getText();
        String telephone = telephoneField.getText();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (password == null || !password.equals(confirmPassword)) {
            errorLabel.setText("Les deux mots de passe ne correspondent pas.");
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
            return;
        }

        try {
            authService.register(nom, prenom, email, telephone, password);
            AlertUtil.showInfo(
                    "Compte créé avec succès",
                    "Votre compte usager a été enregistré. Vous pouvez maintenant vous connecter."
            );
            handleGoToLogin();
        } catch (Exception e) {
            errorLabel.setText(e.getMessage());
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        }
    }

    @FXML
    public void handleGoToLogin() {
        ViewNavigator.switchScene("/fxml/login.fxml", "Sen Thioono Diexna — Connexion", 900, 680);
    }
}
