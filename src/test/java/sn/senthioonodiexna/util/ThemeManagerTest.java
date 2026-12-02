package sn.senthioonodiexna.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.prefs.AbstractPreferences;
import java.util.prefs.Preferences;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ThemeManagerTest {

    @Test
    @DisplayName("Thème clair par défaut et mémorisation locale du thème Mode Nuit / Mode Soleil")
    void testThemeDefaultAndPersistence() {
        InMemoryPreferences prefs = new InMemoryPreferences();
        ThemeManager.setPreferencesForTesting(prefs);

        // Par défaut : Mode Soleil (LIGHT)
        assertEquals(ThemeManager.Theme.LIGHT, ThemeManager.getCurrentTheme());
        assertFalse(ThemeManager.isDarkMode());

        // Bascule vers Mode Nuit
        ThemeManager.Theme next = ThemeManager.toggleTheme(null);
        assertEquals(ThemeManager.Theme.DARK, next);
        assertTrue(ThemeManager.isDarkMode());

        // Simulation d'un redémarrage : rechargement depuis Preferences
        assertEquals(ThemeManager.Theme.DARK, ThemeManager.loadSavedTheme());

        // Retour vers Mode Soleil
        ThemeManager.setTheme(ThemeManager.Theme.LIGHT, null);
        assertEquals(ThemeManager.Theme.LIGHT, ThemeManager.loadSavedTheme());
    }

    static class InMemoryPreferences extends AbstractPreferences {
        private final Map<String, String> store = new HashMap<>();

        InMemoryPreferences() {
            super(null, "");
        }

        @Override protected void putSpi(String key, String value) { store.put(key, value); }
        @Override protected String getSpi(String key) { return store.get(key); }
        @Override protected void removeSpi(String key) { store.remove(key); }
        @Override protected void removeNodeSpi() { store.clear(); }
        @Override protected String[] keysSpi() { return store.keySet().toArray(new String[0]); }
        @Override protected String[] childrenNamesSpi() { return new String[0]; }
        @Override protected AbstractPreferences childSpi(String name) { return null; }
        @Override protected void syncSpi() {}
        @Override protected void flushSpi() {}
    }
}
