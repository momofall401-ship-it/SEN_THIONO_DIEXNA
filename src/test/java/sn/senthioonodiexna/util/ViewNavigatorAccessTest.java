package sn.senthioonodiexna.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ViewNavigatorAccessTest {

    @Test
    @DisplayName("Le catalogue et les fiches détaillées exigent un compte connecté")
    void testCatalogueRequiresAuthenticatedAccount() {
        assertFalse(ViewNavigator.isPublicView("/fxml/catalogue.fxml"));
        assertFalse(ViewNavigator.isPublicView("/fxml/demarche_detail.fxml"));
        assertFalse(ViewNavigator.isPublicView("/fxml/mes_dossiers.fxml"));
        assertFalse(ViewNavigator.isPublicView("/fxml/main_layout.fxml"));
        assertFalse(ViewNavigator.isPublicView(null));
    }

    @Test
    @DisplayName("Seules les vues publiques d'accueil, FAQ, connexion et inscription sont accessibles sans compte")
    void testPublicViewsAllowedWithoutAccount() {
        assertTrue(ViewNavigator.isPublicView("/fxml/home_shell.fxml"));
        assertTrue(ViewNavigator.isPublicView("/fxml/home.fxml"));
        assertTrue(ViewNavigator.isPublicView("/fxml/faq.fxml"));
        assertTrue(ViewNavigator.isPublicView("/fxml/login.fxml"));
        assertTrue(ViewNavigator.isPublicView("/fxml/register.fxml"));
    }
}
