package sn.senthioonodiexna.dao;

import sn.senthioonodiexna.model.HabilitationAgent;

import java.util.List;
import java.util.Optional;

public interface HabilitationDao {
    Optional<HabilitationAgent> findByNumero(String numeroIdentification);
    List<HabilitationAgent> findAll();
    HabilitationAgent create(HabilitationAgent habilitation);
    boolean markAsUsed(String numeroIdentification, int idUtilisateur);
}
