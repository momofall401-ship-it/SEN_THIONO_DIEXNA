package sn.senthioonodiexna.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.layout.FlowPane;
import sn.senthioonodiexna.config.AppSession;
import sn.senthioonodiexna.util.TransitionUtil;
import sn.senthioonodiexna.util.ViewNavigator;

import java.net.URL;
import java.util.ResourceBundle;

public class HomeController implements Initializable {

    @FXML private FlowPane objectivesPane;
    @FXML private FlowPane featuresPane;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (objectivesPane != null) {
            TransitionUtil.animateCardAppear(objectivesPane.getChildren());
        }
        if (featuresPane != null) {
            TransitionUtil.animateCardAppear(featuresPane.getChildren());
        }
    }

    @FXML
    public void handleDiscoverDemarches() {
        navigatePublicOrPrivate("/fxml/catalogue.fxml");
    }

    @FXML
    public void handleOpenCatalogue() {
        navigatePublicOrPrivate("/fxml/catalogue.fxml");
    }

    @FXML
    public void handleOpenFaq() {
        navigatePublicOrPrivate("/fxml/faq.fxml");
    }

    @FXML
    public void handleOpenLogin() {
        ViewNavigator.switchScene("/fxml/login.fxml", "Sen Thioono Diexna — Connexion", 960, 660);
    }

    @FXML
    public void handleOpenRegister() {
        ViewNavigator.switchScene("/fxml/register.fxml", "Sen Thioono Diexna — Inscription", 960, 680);
    }

    private void navigatePublicOrPrivate(String fxmlPath) {
        if (!AppSession.getInstance().isLoggedIn() && !ViewNavigator.isPublicView(fxmlPath)) {
            ViewNavigator.promptAccountRequired("Vous devez posséder un compte et être connecté pour consulter le catalogue des démarches.");
            return;
        }
        if (ViewNavigator.getHomeShellController() != null) {
            ViewNavigator.getHomeShellController().loadView(fxmlPath);
        } else {
            ViewNavigator.loadContent(fxmlPath);
        }
    }
}
