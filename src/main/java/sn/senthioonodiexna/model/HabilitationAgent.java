package sn.senthioonodiexna.model;

import java.time.LocalDateTime;

/**
 * Habilitation administrative attribuant un numéro d'identification unique
 * autorisé pour créer un compte Agent DAF ou Admin & Responsable.
 */
public class HabilitationAgent {
    private int id;
    private String numeroIdentification;
    private Role roleAttribue;
    private Integer idService;
    private String nomService;
    private boolean estUtilise;
    private Integer idUtilisateur;
    private LocalDateTime dateCreation;

    public HabilitationAgent() {}

    public HabilitationAgent(String numeroIdentification, Role roleAttribue, Integer idService) {
        this.numeroIdentification = numeroIdentification;
        this.roleAttribue = roleAttribue;
        this.idService = idService;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNumeroIdentification() { return numeroIdentification; }
    public void setNumeroIdentification(String numeroIdentification) { this.numeroIdentification = numeroIdentification; }

    public Role getRoleAttribue() { return roleAttribue; }
    public void setRoleAttribue(Role roleAttribue) { this.roleAttribue = roleAttribue; }

    public Integer getIdService() { return idService; }
    public void setIdService(Integer idService) { this.idService = idService; }

    public String getNomService() { return nomService; }
    public void setNomService(String nomService) { this.nomService = nomService; }

    public boolean isEstUtilise() { return estUtilise; }
    public void setEstUtilise(boolean estUtilise) { this.estUtilise = estUtilise; }

    public Integer getIdUtilisateur() { return idUtilisateur; }
    public void setIdUtilisateur(Integer idUtilisateur) { this.idUtilisateur = idUtilisateur; }

    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
}
