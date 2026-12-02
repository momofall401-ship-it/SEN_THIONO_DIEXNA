package sn.senthioonodiexna.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import sn.senthioonodiexna.config.AppSession;
import sn.senthioonodiexna.dao.SessionDao;
import sn.senthioonodiexna.dao.UtilisateurDao;
import sn.senthioonodiexna.model.HabilitationAgent;
import sn.senthioonodiexna.model.LoginProfile;
import sn.senthioonodiexna.model.Role;
import sn.senthioonodiexna.model.StatutCompte;
import sn.senthioonodiexna.model.Utilisateur;
import sn.senthioonodiexna.util.PasswordUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AuthServiceTest {

    private AuthService authService;
    private MockUtilisateurDao mockDao;
    private AuthService.InMemorySessionDao sharedSessionDao;
    private AuthService.InMemoryHabilitationDao sharedHabilitationDao;

    @BeforeEach
    void setUp() {
        AppSession.getInstance().clear();
        mockDao = new MockUtilisateurDao();
        sharedSessionDao = new AuthService.InMemorySessionDao();
        sharedHabilitationDao = new AuthService.InMemoryHabilitationDao();
        authService = new AuthService(mockDao, sharedSessionDao, sharedHabilitationDao);

        String passCitizen = PasswordUtil.hashPassword("Secret@123");
        String passPro = PasswordUtil.hashPassword("Pro@2026");

        // Citoyen 1 actif
        mockDao.users.add(new Utilisateur(1, "Diop", "Amadou", "amadou@test.sn", "+221 77 111 22 33",
                passCitizen, Role.CITOYEN, StatutCompte.ACTIF, null));

        // Utilisateur désactivé (RG11)
        mockDao.users.add(new Utilisateur(2, "Sow", "Fatou", "fatou@test.sn", "+221 77 222 33 44",
                passCitizen, Role.CITOYEN, StatutCompte.DESACTIVE, null));

        // Citoyen 2 actif
        mockDao.users.add(new Utilisateur(3, "Diallo", "Mariama", "mariama@test.sn", "+221 77 333 44 55",
                passCitizen, Role.CITOYEN, StatutCompte.ACTIF, null));

        // Agent DAF actif avec numéro d'identification unique
        Utilisateur agentDaf = new Utilisateur(4, "Sarr", "Ibrahima", "agent.daf@senthioono.sn", "+221 77 450 60 70",
                passPro, Role.AGENT, StatutCompte.ACTIF, 3);
        agentDaf.setNumeroIdentification("DAF-2026-001");
        mockDao.users.add(agentDaf);

        // Admin & Responsable actifs avec numéros d'identification uniques
        Utilisateur admin = new Utilisateur(5, "Diop", "Admin", "admin@senthioono.sn", "+221 77 100 20 30",
                passPro, Role.ADMIN, StatutCompte.ACTIF, null);
        admin.setNumeroIdentification("ADM-2026-001");
        mockDao.users.add(admin);

        Utilisateur resp = new Utilisateur(6, "Ndiaye", "Fatou", "responsable.dpaf@senthioono.sn", "+221 77 200 30 40",
                passPro, Role.RESPONSABLE, StatutCompte.ACTIF, 2);
        resp.setNumeroIdentification("RES-2026-001");
        mockDao.users.add(resp);

        // Habilitations disponibles pour la création de comptes pros
        sharedHabilitationDao.create(new HabilitationAgent("DAF-2026-002", Role.AGENT, 3));
        sharedHabilitationDao.create(new HabilitationAgent("RES-2026-002", Role.RESPONSABLE, 2));
        sharedHabilitationDao.create(new HabilitationAgent("ADM-2026-002", Role.ADMIN, null));
    }

    @AfterEach
    void tearDown() {
        AppSession.getInstance().clear();
    }

    @Test
    @DisplayName("Connexion réussie avec identifiants valides et profil Citoyen")
    void testLoginSuccess() {
        Utilisateur logged = authService.login("amadou@test.sn", "Secret@123", LoginProfile.CITOYEN);
        assertNotNull(logged);
        assertEquals("amadou@test.sn", logged.getEmail());
        assertNotNull(AppSession.getInstance().getCurrentSessionToken());
    }

    @Test
    @DisplayName("Échec connexion avec mauvais mot de passe")
    void testLoginWrongPassword() {
        assertThrows(IllegalArgumentException.class, () -> {
            authService.login("amadou@test.sn", "MauvaisMotDePasse", LoginProfile.CITOYEN);
        });
    }

    @Test
    @DisplayName("RG11: Blocage de connexion pour un compte désactivé")
    void testLoginDeactivatedAccount() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            authService.login("fatou@test.sn", "Secret@123", LoginProfile.CITOYEN);
        });
        assertTrue(ex.getMessage().contains("désactivé"));
    }

    @Test
    @DisplayName("RG02: Refus d'inscription avec email déjà existant")
    void testRegisterDuplicateEmail() {
        assertThrows(IllegalArgumentException.class, () -> {
            authService.register("Diop", "Moussa", "amadou@test.sn", "+221 77 333 44 55", "Secret@123");
        });
    }

    @Test
    @DisplayName("Vérification stricte du rôle en base : un citoyen ne peut pas se connecter sous Agent DAF ou Admin")
    void testRoleProfileMismatchBlocked() {
        SecurityException exAgent = assertThrows(SecurityException.class, () -> {
            authService.login("amadou@test.sn", "Secret@123", LoginProfile.AGENT_DAF, "FAUX-ID");
        });
        assertEquals(AuthService.MSG_NUMERO_ID_OBLIGATOIRE, exAgent.getMessage());

        SecurityException exAdmin = assertThrows(SecurityException.class, () -> {
            authService.login("amadou@test.sn", "Secret@123", LoginProfile.ADMIN_RESPONSABLE, null);
        });
        assertEquals(AuthService.MSG_NUMERO_ID_OBLIGATOIRE, exAdmin.getMessage());

        assertThrows(SecurityException.class, () -> {
            authService.login("agent.daf@senthioono.sn", "Pro@2026", LoginProfile.ADMIN_RESPONSABLE, "DAF-2026-001");
        });
    }

    @Test
    @DisplayName("Refus de connexion Agent/Admin si le numéro d'identification unique est manquant ou incorrect")
    void testUniqueIdentificationNumberRequiredForProLogin() {
        IllegalArgumentException exMissing = assertThrows(IllegalArgumentException.class, () -> {
            authService.login("agent.daf@senthioono.sn", "Pro@2026", LoginProfile.AGENT_DAF, "");
        });
        assertEquals(AuthService.MSG_NUMERO_ID_OBLIGATOIRE, exMissing.getMessage());

        SecurityException exWrong = assertThrows(SecurityException.class, () -> {
            authService.login("agent.daf@senthioono.sn", "Pro@2026", LoginProfile.AGENT_DAF, "MAUVAIS-NUM");
        });
        assertEquals(AuthService.MSG_NUMERO_ID_INVALIDE, exWrong.getMessage());
    }

    @Test
    @DisplayName("Création de comptes Agent DAF et Admin & Responsable avec numéro d'identification unique")
    void testRegisterProProfilesWithHabilitation() {
        // Un citoyen normal sans numéro d'identification ne peut pas créer un compte Agent DAF
        assertThrows(IllegalArgumentException.class, () -> {
            authService.registerWithProfile("Ba", "Moussa", "moussa.ba@test.sn", "771234567",
                    "Pro@2026", LoginProfile.AGENT_DAF, "");
        });

        // Numéro inexistant refusé
        assertThrows(SecurityException.class, () -> {
            authService.registerWithProfile("Ba", "Moussa", "moussa.ba@test.sn", "771234567",
                    "Pro@2026", LoginProfile.AGENT_DAF, "DAF-INCONNU");
        });

        // Numéro réservé au Responsable refusé pour Agent DAF
        assertThrows(SecurityException.class, () -> {
            authService.registerWithProfile("Ba", "Moussa", "moussa.ba@test.sn", "771234567",
                    "Pro@2026", LoginProfile.AGENT_DAF, "RES-2026-002");
        });

        // Création valide d'un Agent DAF
        Utilisateur newAgent = authService.registerWithProfile("Ba", "Moussa", "moussa.daf@senthioono.sn",
                "+221 77 555 66 77", "Pro@2026", LoginProfile.AGENT_DAF, "daf-2026-002");
        assertEquals(Role.AGENT, newAgent.getRole());
        assertEquals(3, newAgent.getIdService());
        assertEquals("DAF-2026-002", newAgent.getNumeroIdentification());

        // Réutilisation du même numéro refusée
        assertThrows(IllegalStateException.class, () -> {
            authService.registerWithProfile("Fall", "Awa", "awa.daf@senthioono.sn", "+221 77 888 99 00",
                    "Pro@2026", LoginProfile.AGENT_DAF, "DAF-2026-002");
        });

        // Création valide d'un Responsable / Admin
        Utilisateur newResp = authService.registerWithProfile("Gueye", "Oumar", "oumar.resp@senthioono.sn",
                "+221 77 444 55 66", "Pro@2026", LoginProfile.ADMIN_RESPONSABLE, "RES-2026-002");
        assertEquals(Role.RESPONSABLE, newResp.getRole());
        assertEquals("RES-2026-002", newResp.getNumeroIdentification());

        // Connexion réussie avec le nouveau compte Agent DAF et son numéro unique
        Utilisateur loggedAgent = authService.login("moussa.daf@senthioono.sn", "Pro@2026",
                LoginProfile.AGENT_DAF, "DAF-2026-002");
        assertEquals(newAgent.getId(), loggedAgent.getId());
    }

    @Test
    @DisplayName("Connexion pro tolérant les espaces/casse/tirets et la saisie du N° comme identifiant")
    void testProLoginWithNumeroAsIdentifierAndNormalizedFormat() {
        Utilisateur loggedById = authService.login("daf-2026-001", "Pro@2026", LoginProfile.AGENT_DAF, " daf \u2013 2026 - 001 ");
        assertEquals("agent.daf@senthioono.sn", loggedById.getEmail());
        authService.logout();
    }

    @Test
    @DisplayName("Connexions simultanées autorisées pour plusieurs citoyens")
    void testMultipleCitizensCanConnectSimultaneously() {
        AuthService poste1 = new AuthService(mockDao, sharedSessionDao, sharedHabilitationDao);
        AuthService poste2 = new AuthService(mockDao, sharedSessionDao, sharedHabilitationDao);

        Utilisateur u1 = poste1.login("amadou@test.sn", "Secret@123", LoginProfile.CITOYEN);
        AppSession.getInstance().clear(); // Simule un autre poste client
        Utilisateur u2 = poste2.login("mariama@test.sn", "Secret@123", LoginProfile.CITOYEN);

        assertEquals(1, u1.getId());
        assertEquals(3, u2.getId());
        assertTrue(sharedSessionDao.hasActiveSession(1));
        assertTrue(sharedSessionDao.hasActiveSession(3));
    }

    @Test
    @DisplayName("Session exclusive Agent DAF : refuse la 2e connexion puis libère après déconnexion")
    void testExclusiveSessionAgentDafAndLogoutRelease() {
        AuthService poste1 = new AuthService(mockDao, sharedSessionDao, sharedHabilitationDao);
        AuthService poste2 = new AuthService(mockDao, sharedSessionDao, sharedHabilitationDao);

        poste1.login("agent.daf@senthioono.sn", "Pro@2026", LoginProfile.AGENT_DAF, "DAF-2026-001");
        String tokenPoste1 = AppSession.getInstance().getCurrentSessionToken();

        // Simule un 2e poste tentant de se connecter simultanément
        AppSession.getInstance().clear();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> {
            poste2.login("agent.daf@senthioono.sn", "Pro@2026", LoginProfile.AGENT_DAF, "DAF-2026-001");
        });
        assertEquals(AuthService.MSG_SESSION_CONCURRENTE, ex.getMessage());

        // Libération de la session du poste 1 à la déconnexion
        AppSession.getInstance().setCurrentSessionToken(tokenPoste1);
        poste1.logout();
        assertFalse(sharedSessionDao.hasActiveSession(4));

        // Le poste 2 peut désormais se connecter
        Utilisateur logged2 = poste2.login("agent.daf@senthioono.sn", "Pro@2026", LoginProfile.AGENT_DAF, "DAF-2026-001");
        assertEquals(Role.AGENT, logged2.getRole());
    }

    @Test
    @DisplayName("Session exclusive Admin & Responsable : refus concurrent pour Admin et Responsable")
    void testExclusiveSessionAdminAndResponsable() {
        AuthService poste1 = new AuthService(mockDao, sharedSessionDao, sharedHabilitationDao);
        AuthService poste2 = new AuthService(mockDao, sharedSessionDao, sharedHabilitationDao);

        // Test Admin
        poste1.login("admin@senthioono.sn", "Pro@2026", LoginProfile.ADMIN_RESPONSABLE, "ADM-2026-001");
        AppSession.getInstance().clear();
        IllegalStateException exAdmin = assertThrows(IllegalStateException.class, () -> {
            poste2.login("admin@senthioono.sn", "Pro@2026", LoginProfile.ADMIN_RESPONSABLE, "ADM-2026-001");
        });
        assertEquals(AuthService.MSG_SESSION_CONCURRENTE, exAdmin.getMessage());

        // Test Responsable sous le profil Admin & Responsable
        poste1.login("responsable.dpaf@senthioono.sn", "Pro@2026", LoginProfile.ADMIN_RESPONSABLE, "RES-2026-001");
        AppSession.getInstance().clear();
        IllegalStateException exResp = assertThrows(IllegalStateException.class, () -> {
            poste2.login("responsable.dpaf@senthioono.sn", "Pro@2026", LoginProfile.ADMIN_RESPONSABLE, "RES-2026-001");
        });
        assertEquals(AuthService.MSG_SESSION_CONCURRENTE, exResp.getMessage());
    }

    @Test
    @DisplayName("Libération automatique des sessions expirées après fermeture anormale")
    void testExpiredSessionAutomaticallyReleased() {
        SessionDao expiringDao = new SessionDao() {
            private boolean expiredAlready = true;

            @Override
            public Optional<String> acquireSession(Utilisateur user, LoginProfile profile, String machineInfo, int timeoutSeconds) {
                // La session précédente a expiré (timeout=0 / arrêt brutal), donc la nouvelle doit passer
                expiredAlready = false;
                return Optional.of("new-token-after-crash");
            }

            @Override public boolean refreshHeartbeat(String tokenSession, int timeoutSeconds) { return true; }
            @Override public void releaseSession(String tokenSession, String action) {}
            @Override public void logAuthEvent(Integer id, String email, String profil, String action, String details, String machine) {}
            @Override public boolean hasActiveSession(int idUtilisateur) { return !expiredAlready; }
        };

        AuthService recoveryAuth = new AuthService(mockDao, expiringDao, sharedHabilitationDao);
        Utilisateur admin = recoveryAuth.login("admin@senthioono.sn", "Pro@2026", LoginProfile.ADMIN_RESPONSABLE, "ADM-2026-001");
        assertEquals("admin@senthioono.sn", admin.getEmail());
        assertEquals("new-token-after-crash", AppSession.getInstance().getCurrentSessionToken());
    }

    // Mock DAO pour les tests unitaires isolés
    static class MockUtilisateurDao implements UtilisateurDao {
        List<Utilisateur> users = new ArrayList<>();

        @Override
        public Utilisateur create(Utilisateur u) {
            u.setId(users.size() + 1);
            users.add(u);
            return u;
        }

        @Override
        public Optional<Utilisateur> findById(int id) {
            return users.stream().filter(u -> u.getId() == id).findFirst();
        }

        @Override
        public Optional<Utilisateur> findByEmail(String email) {
            return users.stream().filter(u -> u.getEmail().equalsIgnoreCase(email)).findFirst();
        }

        @Override
        public Optional<Utilisateur> findByNumeroIdentification(String numeroIdentification) {
            return users.stream()
                    .filter(u -> u.getNumeroIdentification() != null
                            && u.getNumeroIdentification().equalsIgnoreCase(numeroIdentification))
                    .findFirst();
        }

        @Override public List<Utilisateur> findAll() { return users; }
        @Override public List<Utilisateur> findByRole(Role role) { return List.of(); }
        @Override public List<Utilisateur> findByService(int idService) { return List.of(); }
        @Override public boolean update(Utilisateur utilisateur) { return true; }
        @Override public boolean updateMotDePasse(int id, String nouveauMotDePasseHash) { return true; }
        @Override public boolean updateStatutCompte(int id, String nouveauStatut) { return true; }
        @Override public boolean delete(int id) { return true; }
    }
}
