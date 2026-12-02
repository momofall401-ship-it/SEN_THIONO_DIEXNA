package sn.senthioonodiexna.dao;

import sn.senthioonodiexna.model.LoginProfile;
import sn.senthioonodiexna.model.Utilisateur;

import java.util.Optional;

public interface SessionDao {

    /**
     * Tente d'ouvrir une session en base de données.
     * Pour les rôles exclusifs (Agent DAF, Admin & Responsable), échoue atomiquement
     * et retourne Optional.empty() si une session active non expirée existe déjà.
     */
    Optional<String> acquireSession(Utilisateur user, LoginProfile profile, String machineInfo, int timeoutSeconds);

    /**
     * Prolonge la date d'expiration de la session active (heartbeat).
     */
    boolean refreshHeartbeat(String tokenSession, int timeoutSeconds);

    /**
     * Libère une session active lors de la déconnexion ou fermeture de l'application.
     */
    void releaseSession(String tokenSession, String action);

    /**
     * Journalise un événement de connexion / refus / déconnexion.
     */
    void logAuthEvent(Integer idUtilisateur, String emailTente, String profilTente, String action, String details, String machineInfo);

    /**
     * Vérifie si un utilisateur possède actuellement une session active non expirée.
     */
    boolean hasActiveSession(int idUtilisateur);
}
