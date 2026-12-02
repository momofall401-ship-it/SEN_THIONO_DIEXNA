package sn.senthioonodiexna.util;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.DialogPane;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.util.prefs.Preferences;

/**
 * Gestionnaire centralisé des thèmes Mode Soleil (clair) et Mode Nuit (sombre)
 * avec persistance locale via java.util.prefs.Preferences.
 */
public class ThemeManager {

    private static final Logger logger = LoggerFactory.getLogger(ThemeManager.class);
    private static final String PREF_KEY_THEME = "app.theme";
    private static final String GLOBAL_CSS = "/css/global.css";
    private static final String LIGHT_CSS = "/css/light-theme.css";
    private static final String DARK_CSS = "/css/dark-theme.css";

    public enum Theme {
        LIGHT("☀️ Mode Soleil", "Passer en mode nuit"),
        DARK("🌙 Mode Nuit", "Passer en mode soleil");

        private final String label;
        private final String tooltip;

        Theme(String label, String tooltip) {
            this.label = label;
            this.tooltip = tooltip;
        }

        public String getLabel() {
            return label;
        }

        public String getTooltip() {
            return tooltip;
        }
    }

    private static Preferences preferences = Preferences.userNodeForPackage(ThemeManager.class);
    private static Theme currentTheme = loadSavedTheme();

    private ThemeManager() {}

    static void setPreferencesForTesting(Preferences customPrefs) {
        preferences = customPrefs;
        currentTheme = loadSavedTheme();
    }

    public static Theme loadSavedTheme() {
        try {
            String saved = preferences.get(PREF_KEY_THEME, Theme.LIGHT.name());
            return Theme.valueOf(saved);
        } catch (Exception e) {
            return Theme.LIGHT;
        }
    }

    public static Theme getCurrentTheme() {
        return currentTheme;
    }

    public static boolean isDarkMode() {
        return currentTheme == Theme.DARK;
    }

    public static void setTheme(Theme theme, Scene scene) {
        currentTheme = (theme != null) ? theme : Theme.LIGHT;
        saveThemePreference(currentTheme);
        if (scene != null) {
            applyTheme(scene);
        }
    }

    public static Theme toggleTheme(Scene scene) {
        Theme next = (currentTheme == Theme.LIGHT) ? Theme.DARK : Theme.LIGHT;
        setTheme(next, scene);
        return next;
    }

    public static void applyTheme(Scene scene) {
        if (scene == null) return;
        scene.getStylesheets().clear();
        String globalUrl = resolveCss(GLOBAL_CSS);
        String themeUrl = resolveCss(currentTheme == Theme.DARK ? DARK_CSS : LIGHT_CSS);
        if (globalUrl != null) scene.getStylesheets().add(globalUrl);
        if (themeUrl != null) scene.getStylesheets().add(themeUrl);
    }

    public static void applyTheme(DialogPane dialogPane) {
        if (dialogPane == null) return;
        dialogPane.getStylesheets().clear();
        String globalUrl = resolveCss(GLOBAL_CSS);
        String themeUrl = resolveCss(currentTheme == Theme.DARK ? DARK_CSS : LIGHT_CSS);
        if (globalUrl != null) dialogPane.getStylesheets().add(globalUrl);
        if (themeUrl != null) dialogPane.getStylesheets().add(themeUrl);
    }

    public static void updateToggleButton(Button button) {
        if (button == null) return;
        // Affiche l'icône/libellé du thème actif ou cible de manière intuitive
        if (currentTheme == Theme.LIGHT) {
            button.setText("🌙 Mode Nuit");
        } else {
            button.setText("☀️ Mode Soleil");
        }
    }

    private static void saveThemePreference(Theme theme) {
        try {
            preferences.put(PREF_KEY_THEME, theme.name());
            preferences.flush();
        } catch (Exception e) {
            logger.warn("Impossible de sauvegarder le thème localement : {}", e.getMessage());
        }
    }

    private static String resolveCss(String path) {
        URL url = ThemeManager.class.getResource(path);
        return url != null ? url.toExternalForm() : null;
    }
}
