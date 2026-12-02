package sn.senthioonodiexna.dao.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.senthioonodiexna.config.DatabaseConfig;
import sn.senthioonodiexna.dao.SessionDao;
import sn.senthioonodiexna.model.LoginProfile;
import sn.senthioonodiexna.model.Role;
import sn.senthioonodiexna.model.Utilisateur;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.Optional;
import java.util.UUID;

public class SessionDaoImpl implements SessionDao {

    private static final Logger logger = LoggerFactory.getLogger(SessionDaoImpl.class);

    @Override
    public Optional<String> acquireSession(Utilisateur user, LoginProfile profile, String machineInfo, int timeoutSeconds) {
        if (user == null) return Optional.empty();

        boolean exclusive = user.getRole() != Role.CITOYEN || (profile != null && profile.requiresExclusiveSession());
        String profilCode = profile != null ? profile.name() : user.getRole().name();
        String token = UUID.randomUUID().toString();

        try (Connection conn = DatabaseConfig.getConnection()) {
            boolean previousAutoCommit = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                // 1. Verrou pessimiste sur l'utilisateur pour empêcher toute race condition entre 2 postes
                try (PreparedStatement lockPs = conn.prepareStatement("SELECT id FROM utilisateur WHERE id = ? FOR UPDATE")) {
                    lockPs.setInt(1, user.getId());
                    lockPs.executeQuery();
                }

                // 2. Expiration automatique des sessions inactives (fermeture anormale, crash)
                expireStaleSessions(conn, user.getId(), user.getEmail(), profilCode, machineInfo);

                // 3. Vérification de concurrence stricte pour Agent DAF et Admin & Responsable
                if (exclusive) {
                    String checkSql = "SELECT COUNT(*) FROM session_active WHERE id_utilisateur = ? AND est_active = 1 AND expire_le > NOW()";
                    try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                        checkPs.setInt(1, user.getId());
                        try (ResultSet rs = checkPs.executeQuery()) {
                            if (rs.next() && rs.getInt(1) > 0) {
                                insertJournal(conn, user.getId(), user.getEmail(), profilCode,
                                        "CONNEXION_REFUSEE", "Session déjà active sur un autre poste ou fenêtre.", machineInfo);
                                conn.commit();
                                return Optional.empty();
                            }
                        }
                    }
                }

                // 4. Création de la nouvelle session active
                String insertSql = "INSERT INTO session_active " +
                        "(token_session, id_utilisateur, profil_connexion, machine_info, date_connexion, derniere_activite, expire_le, est_active) " +
                        "VALUES (?, ?, ?, ?, NOW(), NOW(), DATE_ADD(NOW(), INTERVAL ? SECOND), 1)";
                try (PreparedStatement insPs = conn.prepareStatement(insertSql)) {
                    insPs.setString(1, token);
                    insPs.setInt(2, user.getId());
                    insPs.setString(3, profilCode);
                    insPs.setString(4, machineInfo);
                    insPs.setInt(5, timeoutSeconds);
                    insPs.executeUpdate();
                }

                insertJournal(conn, user.getId(), user.getEmail(), profilCode,
                        "CONNEXION_REUSSIE", "Session ouverte (" + user.getRole().name() + ").", machineInfo);

                conn.commit();
                return Optional.of(token);
            } catch (SQLException e) {
                conn.rollback();
                logger.error("Erreur transaction acquireSession : {}", e.getMessage());
                throw new RuntimeException("Erreur lors de l'ouverture de session sécurisée.", e);
            } finally {
                conn.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException e) {
            logger.error("Erreur connexion acquireSession : {}", e.getMessage());
            throw new RuntimeException("Impossible de vérifier la session en base de données.", e);
        }
    }

    private void expireStaleSessions(Connection conn, int userId, String email, String profil, String machineInfo) throws SQLException {
        String findExpired = "SELECT COUNT(*) FROM session_active WHERE id_utilisateur = ? AND est_active = 1 AND expire_le <= NOW()";
        int expiredCount = 0;
        try (PreparedStatement ps = conn.prepareStatement(findExpired)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    expiredCount = rs.getInt(1);
                }
            }
        }
        if (expiredCount > 0) {
            String upd = "UPDATE session_active SET est_active = 0 WHERE est_active = 1 AND expire_le <= NOW()";
            try (PreparedStatement ps = conn.prepareStatement(upd)) {
                ps.executeUpdate();
            }
            insertJournal(conn, userId, email, profil, "SESSION_EXPIREE",
                    expiredCount + " session(s) inactive(s) expirée(s) automatiquement libérée(s).", machineInfo);
        }
    }

    @Override
    public boolean refreshHeartbeat(String tokenSession, int timeoutSeconds) {
        if (tokenSession == null || tokenSession.isBlank()) return false;
        String sql = "UPDATE session_active SET derniere_activite = NOW(), expire_le = DATE_ADD(NOW(), INTERVAL ? SECOND) " +
                     "WHERE token_session = ? AND est_active = 1";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, timeoutSeconds);
            ps.setString(2, tokenSession);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.warn("Erreur heartbeat session : {}", e.getMessage());
            return false;
        }
    }

    @Override
    public void releaseSession(String tokenSession, String action) {
        if (tokenSession == null || tokenSession.isBlank()) return;
        String selectSql = "SELECT s.id_utilisateur, s.profil_connexion, s.machine_info, u.email " +
                           "FROM session_active s JOIN utilisateur u ON s.id_utilisateur = u.id " +
                           "WHERE s.token_session = ? AND s.est_active = 1";
        String updateSql = "UPDATE session_active SET est_active = 0, derniere_activite = NOW() WHERE token_session = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            Integer userId = null;
            String profil = null;
            String machine = null;
            String email = "inconnu";

            try (PreparedStatement sel = conn.prepareStatement(selectSql)) {
                sel.setString(1, tokenSession);
                try (ResultSet rs = sel.executeQuery()) {
                    if (rs.next()) {
                        userId = rs.getInt("id_utilisateur");
                        profil = rs.getString("profil_connexion");
                        machine = rs.getString("machine_info");
                        email = rs.getString("email");
                    }
                }
            }

            try (PreparedStatement upd = conn.prepareStatement(updateSql)) {
                upd.setString(1, tokenSession);
                upd.executeUpdate();
            }

            if (userId != null) {
                String journalAction = (action != null && !action.isBlank()) ? action : "DECONNEXION";
                insertJournal(conn, userId, email, profil, journalAction, "Session libérée proprement.", machine);
            }
        } catch (SQLException e) {
            logger.warn("Erreur releaseSession : {}", e.getMessage());
        }
    }

    @Override
    public void logAuthEvent(Integer idUtilisateur, String emailTente, String profilTente, String action, String details, String machineInfo) {
        try (Connection conn = DatabaseConfig.getConnection()) {
            insertJournal(conn, idUtilisateur, emailTente, profilTente, action, details, machineInfo);
        } catch (SQLException e) {
            logger.warn("Erreur logAuthEvent : {}", e.getMessage());
        }
    }

    @Override
    public boolean hasActiveSession(int idUtilisateur) {
        String sql = "SELECT COUNT(*) FROM session_active WHERE id_utilisateur = ? AND est_active = 1 AND expire_le > NOW()";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            logger.error("Erreur hasActiveSession : {}", e.getMessage());
            return false;
        }
    }

    private void insertJournal(Connection conn, Integer idUtilisateur, String emailTente, String profilTente,
                               String action, String details, String machineInfo) throws SQLException {
        String sql = "INSERT INTO journal_connexion (id_utilisateur, email_tente, profil_tente, action, details, machine_info) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            if (idUtilisateur != null && idUtilisateur > 0) {
                ps.setInt(1, idUtilisateur);
            } else {
                ps.setNull(1, Types.INTEGER);
            }
            ps.setString(2, emailTente != null ? emailTente : "");
            ps.setString(3, profilTente);
            ps.setString(4, action);
            ps.setString(5, details);
            ps.setString(6, machineInfo);
            ps.executeUpdate();
        }
    }
}
