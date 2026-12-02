package sn.senthioonodiexna.model;

/**
 * Les trois profils proposés sur l'écran de connexion.
 * Le rôle réel de l'utilisateur est toujours vérifié en base de données.
 */
public enum LoginProfile {
    CITOYEN("Citoyen", "Préparez vos démarches, complétez vos checklists et suivez vos dossiers personnels."),
    AGENT_DAF("Agent DAF", "Espace guichet réservé aux agents administratifs (session exclusive unique)."),
    ADMIN_RESPONSABLE("Admin & Responsable", "Supervision, statistiques, gestion du catalogue et des comptes (session exclusive unique).");

    private final String libelle;
    private final String description;

    LoginProfile(String libelle, String description) {
        this.libelle = libelle;
        this.description = description;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getDescription() {
        return description;
    }

    public boolean matchesRole(Role role) {
        if (role == null) return false;
        return switch (this) {
            case CITOYEN -> role == Role.CITOYEN;
            case AGENT_DAF -> role == Role.AGENT;
            case ADMIN_RESPONSABLE -> role == Role.ADMIN || role == Role.RESPONSABLE;
        };
    }

    public boolean requiresExclusiveSession() {
        return this == AGENT_DAF || this == ADMIN_RESPONSABLE;
    }
}
