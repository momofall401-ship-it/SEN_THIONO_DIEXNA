package sn.senthioonodiexna.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.senthioonodiexna.config.AppSession;
import sn.senthioonodiexna.dao.HabilitationDao;
import sn.senthioonodiexna.dao.SessionDao;
import sn.senthioonodiexna.dao.UtilisateurDao;
import sn.senthioonodiexna.dao.impl.HabilitationDaoImpl;
import sn.senthioonodiexna.dao.impl.SessionDaoImpl;
import sn.senthioonodiexna.dao.impl.UtilisateurDaoImpl;
import sn.senthioonodiexna.model.HabilitationAgent;
import sn.senthioonodiexna.model.LoginProfile;
import sn.senthioonodiexna.model.Role;
import sn.senthioonodiexna.model.StatutCompte;
import sn.senthioonodiexna.model.Utilisateur;
import sn.senthioonodiexna.util.PasswordUtil;
import sn.senthioonodiexna.util.ValidationUtil;

import java.net.InetAddress;
import java.security.SecureRandom;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class AuthService {

    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);

    public static final String MSG_SESSION_CONCURRENTE =
            "Ce compte est déjà utilisé par une autre personne. Veuillez réessayer ultérieurement.";

    public static final String MSG_NUMERO_ID_OBLIGATOIRE =
            "Accès refusé : un numéro d'identification unique valide d'Agent DAF ou d'Admin & Responsable est obligatoire. Un citoyen normal ne possède pas ce numéro d'identification.";

    public static final String MSG_NUMERO_ID_INVALIDE =
            "Numéro d'identification unique invalide ou ne correspondant pas à ce compte.";

    public static final int SESSION_TIMEOUT_SECONDS = 120;
    private static final int HEARTBEAT_INTERVAL_SECONDS = 30;

    private static final ScheduledExecutorService HEARTBEAT_SCHEDULER =
            Executors.newSingleThreadScheduledExecutor(r -> {
                Thread t = new Thread(r, "SessionHeartbeatThread");
                t.setDaemon(true);
                return t;
            });
    private static ScheduledFuture<?> activeHeartbeatTask;

    private final UtilisateurDao utilisateurDao;
    private final SessionDao sessionDao;
    private final HabilitationDao habilitationDao;
    private final boolean heartbeatEnabled;

    public AuthService() {
        this(new UtilisateurDaoImpl(), new SessionDaoImpl(), new HabilitationDaoImpl(), true);
    }

    public AuthService(UtilisateurDao utilisateurDao) {
        this(utilisateurDao, new InMemorySessionDao(), new InMemoryHabilitationDao(), false);
    }

    public AuthService(UtilisateurDao utilisateurDao, SessionDao sessionDao) {
        this(utilisateurDao, sessionDao, new InMemoryHabilitationDao(), false);
    }

    public AuthService(UtilisateurDao utilisateurDao, SessionDao sessionDao, HabilitationDao habilitationDao) {
        this(utilisateurDao, sessionDao, habilitationDao, false);
    }

    private AuthService(UtilisateurDao utilisateurDao, SessionDao sessionDao, HabilitationDao habilitationDao, boolean heartbeatEnabled) {
        this.utilisateurDao = utilisateurDao;
        this.sessionDao = sessionDao;
        this.habilitationDao = habilitationDao;
        this.heartbeatEnabled = heartbeatEnabled;
    }

    public Utilisateur register(String nom, String prenom, String email, String telephone, String password) {
        return registerWithProfile(nom, prenom, email, telephone, password, LoginProfile.CITOYEN, null);
    }

    public Utilisateur registerWithProfile(String nom, String prenom, String email, String telephone,
                                           String password, LoginProfile profile, String numeroIdentification) {
        if (ValidationUtil.isBlank(nom) || ValidationUtil.isBlank(prenom)) {
            throw new IllegalArgumentException("Le nom et le prénom sont obligatoires.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new IllegalArgumentException("Adresse email invalide.");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            throw new IllegalArgumentException("Le mot de passe doit contenir au moins 6 caractères.");
        }
        if (!ValidationUtil.isValidPhone(telephone)) {
            throw new IllegalArgumentException("Numéro de téléphone sénégalais invalide (ex: +221 77 123 45 67 ou 771234567).");
        }

        // RG02: L'adresse e-mail d'un compte doit être unique
        if (utilisateurDao.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Un compte existe déjà avec cette adresse email.");
        }

        LoginProfile targetProfile = profile != null ? profile : LoginProfile.CITOYEN;
        String hash = PasswordUtil.hashPassword(password);

        if (targetProfile == LoginProfile.CITOYEN) {
            Utilisateur user = new Utilisateur(nom.trim(), prenom.trim(), email.trim().toLowerCase(),
                    telephone != null ? telephone.trim() : null, hash, Role.CITOYEN, StatutCompte.ACTIF, null);
            return utilisateurDao.create(user);
        }

        // Création contrôlée d'un compte Agent DAF ou Admin & Responsable via numéro d'identification unique
        if (ValidationUtil.isBlank(numeroIdentification)) {
            throw new IllegalArgumentException(
                    "Un numéro d'identification unique délivré par l'administration est obligatoire pour créer un compte " + targetProfile.getLibelle() + "."
            );
        }

        String cleanNum = normalizeNumeroId(numeroIdentification);
        Optional<HabilitationAgent> optHab = habilitationDao.findByNumero(cleanNum);
        if (optHab.isEmpty()) {
            throw new SecurityException(
                    "Numéro d'identification unique « " + cleanNum + " » introuvable ou non habilité. Un citoyen normal ne peut pas créer ce type de compte sans habilitation officielle."
            );
        }

        HabilitationAgent hab = optHab.get();
        if (hab.isEstUtilise() || utilisateurDao.findByNumeroIdentification(cleanNum).isPresent()) {
            throw new IllegalStateException("Ce numéro d'identification unique est déjà attribué à un autre compte actif.");
        }

        if (!targetProfile.matchesRole(hab.getRoleAttribue())) {
            throw new SecurityException(
                    "Ce numéro d'identification unique est réservé au rôle « " + hab.getRoleAttribue().getLibelle() +
                    " » et ne correspond pas au profil « " + targetProfile.getLibelle() + " »."
            );
        }

        Utilisateur proUser = new Utilisateur(
                nom.trim(),
                prenom.trim(),
                email.trim().toLowerCase(),
                telephone != null ? telephone.trim() : null,
                hash,
                hab.getRoleAttribue(),
                StatutCompte.ACTIF,
                hab.getIdService()
        );
        proUser.setNumeroIdentification(cleanNum);

        Utilisateur created = utilisateurDao.create(proUser);
        habilitationDao.markAsUsed(cleanNum, created.getId());
        return created;
    }

    public Utilisateur login(String email, String password) {
        return login(email, password, null, null);
    }

    public Utilisateur login(String email, String password, LoginProfile selectedProfile) {
        return login(email, password, selectedProfile, null);
    }

    public Utilisateur login(String email, String password, LoginProfile selectedProfile, String numeroIdentification) {
        if (ValidationUtil.isBlank(email) || ValidationUtil.isBlank(password)) {
            throw new IllegalArgumentException("Veuillez saisir votre adresse e-mail et votre mot de passe.");
        }

        String cleanEmail = email.trim().toLowerCase();
        String normalizedIdent = normalizeNumeroId(email);
        String machineInfo = resolveMachineInfo();
        String profilCode = selectedProfile != null ? selectedProfile.name() : null;

        Optional<Utilisateur> optUser = utilisateurDao.findByEmail(cleanEmail);
        if (optUser.isEmpty() && !normalizedIdent.isEmpty()) {
            optUser = utilisateurDao.findByNumeroIdentification(normalizedIdent);
        }
        if (optUser.isEmpty()) {
            sessionDao.logAuthEvent(null, cleanEmail, profilCode, "CONNEXION_REFUSEE",
                    "Compte introuvable.", machineInfo);
            throw new IllegalArgumentException("Identifiants incorrects (e-mail, identifiant ou mot de passe invalide).");
        }

        Utilisateur user = optUser.get();

        // RG11: Un compte désactivé ne peut pas se connecter
        if (user.getStatutCompte() == StatutCompte.DESACTIVE) {
            sessionDao.logAuthEvent(user.getId(), cleanEmail, profilCode, "CONNEXION_REFUSEE",
                    "Compte désactivé (RG11).", machineInfo);
            throw new IllegalStateException("Ce compte a été désactivé par l'administration. Veuillez contacter le support.");
        }

        if (!PasswordUtil.checkPassword(password, user.getMotDePasseHash())) {
            sessionDao.logAuthEvent(user.getId(), cleanEmail, profilCode, "CONNEXION_REFUSEE",
                    "Mot de passe invalide.", machineInfo);
            throw new IllegalArgumentException("Identifiants incorrects (e-mail ou mot de passe invalide).");
        }

        // Vérification stricte du rôle réel et du numéro d'identification unique pour Agent DAF et Admin & Responsable
        if (selectedProfile != null && selectedProfile.requiresExclusiveSession()) {
            if (user.getRole() == Role.CITOYEN) {
                sessionDao.logAuthEvent(user.getId(), cleanEmail, profilCode, "CONNEXION_REFUSEE",
                        "Tentative de connexion d'un citoyen sur le profil " + selectedProfile.getLibelle() + " sans numéro d'identification.", machineInfo);
                throw new SecurityException(MSG_NUMERO_ID_OBLIGATOIRE);
            }
            if (!selectedProfile.matchesRole(user.getRole())) {
                sessionDao.logAuthEvent(user.getId(), cleanEmail, profilCode, "CONNEXION_REFUSEE",
                        "Profil non autorisé pour le rôle " + user.getRole().name() + ".", machineInfo);
                throw new SecurityException("Ce compte n'est pas autorisé pour le profil « " + selectedProfile.getLibelle() + " ».");
            }
            if (ValidationUtil.isBlank(numeroIdentification)) {
                sessionDao.logAuthEvent(user.getId(), cleanEmail, profilCode, "CONNEXION_REFUSEE",
                        "Numéro d'identification unique non fourni.", machineInfo);
                throw new IllegalArgumentException(MSG_NUMERO_ID_OBLIGATOIRE);
            }
            String expectedNum = normalizeNumeroId(user.getNumeroIdentification());
            String providedNum = normalizeNumeroId(numeroIdentification);
            if (expectedNum.isEmpty() || !expectedNum.equals(providedNum)) {
                sessionDao.logAuthEvent(user.getId(), cleanEmail, profilCode, "CONNEXION_REFUSEE",
                        "Numéro d'identification unique incorrect.", machineInfo);
                throw new SecurityException(MSG_NUMERO_ID_INVALIDE);
            }
        } else if (selectedProfile == LoginProfile.CITOYEN && !selectedProfile.matchesRole(user.getRole())) {
            sessionDao.logAuthEvent(user.getId(), cleanEmail, profilCode, "CONNEXION_REFUSEE",
                    "Compte professionnel sur profil Citoyen.", machineInfo);
            throw new SecurityException("Ce compte professionnel doit se connecter via l'espace Agent DAF ou Admin & Responsable avec son numéro d'identification unique.");
        }

        // Si un utilisateur était déjà connecté dans cette fenêtre, libérer proprement sa session précédente
        if (AppSession.getInstance().getCurrentSessionToken() != null) {
            logout();
        }

        // Contrôle atomique des sessions concurrentes côté base de données
        LoginProfile effectiveProfile = selectedProfile != null ? selectedProfile : resolveProfileFromRole(user.getRole());
        Optional<String> tokenOpt = sessionDao.acquireSession(user, effectiveProfile, machineInfo, SESSION_TIMEOUT_SECONDS);
        if (tokenOpt.isEmpty()) {
            throw new IllegalStateException(MSG_SESSION_CONCURRENTE);
        }

        String token = tokenOpt.get();
        AppSession.getInstance().setCurrentUser(user);
        AppSession.getInstance().setCurrentProfile(effectiveProfile);
        AppSession.getInstance().setCurrentSessionToken(token);

        if (heartbeatEnabled) {
            startHeartbeat(token);
        }

        return user;
    }

    public synchronized void logout() {
        stopHeartbeat();
        String token = AppSession.getInstance().getCurrentSessionToken();
        if (token != null && !token.isBlank()) {
            sessionDao.releaseSession(token, "DECONNEXION");
        }
        AppSession.getInstance().clear();
    }

    public boolean hasActiveSession(int userId) {
        return sessionDao.hasActiveSession(userId);
    }

    public HabilitationAgent generateHabilitation(Role role, Integer idService) {
        if (role == null || role == Role.CITOYEN) {
            throw new IllegalArgumentException("Un numéro d'identification unique ne peut être émis que pour Agent, Responsable ou Admin.");
        }
        String prefix = switch (role) {
            case AGENT -> "DAF";
            case RESPONSABLE -> "RES";
            case ADMIN -> "ADM";
            default -> "PRO";
        };
        SecureRandom random = new SecureRandom();
        String code;
        int attempts = 0;
        do {
            int num = 100 + random.nextInt(900);
            code = prefix + "-" + Year.now().getValue() + "-" + num;
            attempts++;
        } while (habilitationDao.findByNumero(code).isPresent() && attempts < 50);

        HabilitationAgent hab = new HabilitationAgent(code, role, idService);
        return habilitationDao.create(hab);
    }

    public List<HabilitationAgent> getAllHabilitations() {
        return habilitationDao.findAll();
    }

    private LoginProfile resolveProfileFromRole(Role role) {
        if (role == Role.AGENT) return LoginProfile.AGENT_DAF;
        if (role == Role.ADMIN || role == Role.RESPONSABLE) return LoginProfile.ADMIN_RESPONSABLE;
        return LoginProfile.CITOYEN;
    }

    private static String normalizeNumeroId(String raw) {
        if (raw == null) return "";
        return raw.trim()
                .replace('\u2013', '-')
                .replace('\u2014', '-')
                .replace('\u2212', '-')
                .replaceAll("\\s*-\\s*", "-")
                .replaceAll("\\s+", "")
                .toUpperCase();
    }

    private synchronized void startHeartbeat(String token) {
        stopHeartbeat();
        activeHeartbeatTask = HEARTBEAT_SCHEDULER.scheduleAtFixedRate(() -> {
            try {
                if (token.equals(AppSession.getInstance().getCurrentSessionToken())) {
                    sessionDao.refreshHeartbeat(token, SESSION_TIMEOUT_SECONDS);
                }
            } catch (Exception e) {
                logger.debug("Erreur heartbeat ignorée : {}", e.getMessage());
            }
        }, HEARTBEAT_INTERVAL_SECONDS, HEARTBEAT_INTERVAL_SECONDS, TimeUnit.SECONDS);
    }

    private synchronized void stopHeartbeat() {
        if (activeHeartbeatTask != null) {
            activeHeartbeatTask.cancel(false);
            activeHeartbeatTask = null;
        }
    }

    private String resolveMachineInfo() {
        try {
            String host = InetAddress.getLocalHost().getHostName();
            String osUser = System.getProperty("user.name", "user");
            return host + " (" + osUser + ")";
        } catch (Exception e) {
            return System.getProperty("user.name", "local");
        }
    }

    public boolean updateProfile(int userId, String nom, String prenom, String telephone) {
        Optional<Utilisateur> optUser = utilisateurDao.findById(userId);
        if (optUser.isEmpty()) return false;

        Utilisateur user = optUser.get();
        user.setNom(nom.trim());
        user.setPrenom(prenom.trim());
        user.setTelephone(telephone != null ? telephone.trim() : null);

        boolean updated = utilisateurDao.update(user);
        if (updated && AppSession.getInstance().getCurrentUser() != null && AppSession.getInstance().getCurrentUser().getId() == userId) {
            AppSession.getInstance().setCurrentUser(user);
        }
        return updated;
    }

    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        Optional<Utilisateur> optUser = utilisateurDao.findById(userId);
        if (optUser.isEmpty()) return false;

        Utilisateur user = optUser.get();
        if (!PasswordUtil.checkPassword(oldPassword, user.getMotDePasseHash())) {
            throw new IllegalArgumentException("L'ancien mot de passe est incorrect.");
        }

        if (!ValidationUtil.isValidPassword(newPassword)) {
            throw new IllegalArgumentException("Le nouveau mot de passe doit contenir au moins 6 caractères.");
        }

        String newHash = PasswordUtil.hashPassword(newPassword);
        return utilisateurDao.updateMotDePasse(userId, newHash);
    }

    // Gestion administrative
    public List<Utilisateur> getAllUsers() {
        return utilisateurDao.findAll();
    }

    public boolean toggleAccountStatus(int userId) {
        Optional<Utilisateur> optUser = utilisateurDao.findById(userId);
        if (optUser.isEmpty()) return false;

        Utilisateur user = optUser.get();
        StatutCompte newStatus = (user.getStatutCompte() == StatutCompte.ACTIF) ? StatutCompte.DESACTIVE : StatutCompte.ACTIF;
        return utilisateurDao.updateStatutCompte(userId, newStatus.name());
    }

    public boolean updateUserRoleAndService(int userId, Role newRole, Integer newServiceId) {
        Optional<Utilisateur> optUser = utilisateurDao.findById(userId);
        if (optUser.isEmpty()) return false;

        Utilisateur user = optUser.get();
        user.setRole(newRole);
        user.setIdService(newServiceId);
        return utilisateurDao.update(user);
    }

    public static class InMemorySessionDao implements SessionDao {
        private static final class Entry {
            final int userId;
            long expiresAtMs;
            boolean active = true;

            Entry(int userId, long expiresAtMs) {
                this.userId = userId;
                this.expiresAtMs = expiresAtMs;
            }
        }

        private final Map<String, Entry> sessions = new ConcurrentHashMap<>();

        @Override
        public synchronized Optional<String> acquireSession(Utilisateur user, LoginProfile profile, String machineInfo, int timeoutSeconds) {
            long now = System.currentTimeMillis();
            sessions.values().forEach(e -> {
                if (e.active && e.expiresAtMs <= now) {
                    e.active = false;
                }
            });

            boolean exclusive = user.getRole() != Role.CITOYEN || (profile != null && profile.requiresExclusiveSession());
            if (exclusive) {
                boolean alreadyActive = sessions.values().stream()
                        .anyMatch(e -> e.active && e.userId == user.getId() && e.expiresAtMs > now);
                if (alreadyActive) {
                    return Optional.empty();
                }
            }

            String token = UUID.randomUUID().toString();
            sessions.put(token, new Entry(user.getId(), now + timeoutSeconds * 1000L));
            return Optional.of(token);
        }

        @Override
        public boolean refreshHeartbeat(String tokenSession, int timeoutSeconds) {
            Entry e = sessions.get(tokenSession);
            if (e != null && e.active) {
                e.expiresAtMs = System.currentTimeMillis() + timeoutSeconds * 1000L;
                return true;
            }
            return false;
        }

        @Override
        public void releaseSession(String tokenSession, String action) {
            Entry e = sessions.get(tokenSession);
            if (e != null) {
                e.active = false;
            }
        }

        @Override
        public void logAuthEvent(Integer idUtilisateur, String emailTente, String profilTente, String action, String details, String machineInfo) {
        }

        @Override
        public boolean hasActiveSession(int idUtilisateur) {
            long now = System.currentTimeMillis();
            return sessions.values().stream()
                    .anyMatch(e -> e.active && e.userId == idUtilisateur && e.expiresAtMs > now);
        }
    }

    public static class InMemoryHabilitationDao implements HabilitationDao {
        private final List<HabilitationAgent> items = new ArrayList<>();

        @Override
        public Optional<HabilitationAgent> findByNumero(String numeroIdentification) {
            if (numeroIdentification == null) return Optional.empty();
            return items.stream()
                    .filter(h -> h.getNumeroIdentification().equalsIgnoreCase(numeroIdentification.trim()))
                    .findFirst();
        }

        @Override
        public List<HabilitationAgent> findAll() {
            return new ArrayList<>(items);
        }

        @Override
        public HabilitationAgent create(HabilitationAgent h) {
            h.setId(items.size() + 1);
            items.add(h);
            return h;
        }

        @Override
        public boolean markAsUsed(String numeroIdentification, int idUtilisateur) {
            Optional<HabilitationAgent> opt = findByNumero(numeroIdentification);
            if (opt.isPresent() && !opt.get().isEstUtilise()) {
                opt.get().setEstUtilise(true);
                opt.get().setIdUtilisateur(idUtilisateur);
                return true;
            }
            return false;
        }
    }
}
