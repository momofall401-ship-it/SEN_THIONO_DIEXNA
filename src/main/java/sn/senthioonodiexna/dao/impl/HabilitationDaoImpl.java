package sn.senthioonodiexna.dao.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sn.senthioonodiexna.config.DatabaseConfig;
import sn.senthioonodiexna.dao.HabilitationDao;
import sn.senthioonodiexna.model.HabilitationAgent;
import sn.senthioonodiexna.model.Role;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HabilitationDaoImpl implements HabilitationDao {

    private static final Logger logger = LoggerFactory.getLogger(HabilitationDaoImpl.class);

    private static final String SELECT_BASE =
            "SELECT h.id, h.numero_identification, h.role_attribue, h.id_service, h.est_utilise, " +
            "h.id_utilisateur, h.date_creation, s.nom AS nom_service " +
            "FROM habilitation_agent h " +
            "LEFT JOIN service_administratif s ON h.id_service = s.id ";

    @Override
    public Optional<HabilitationAgent> findByNumero(String numeroIdentification) {
        if (numeroIdentification == null || numeroIdentification.isBlank()) {
            return Optional.empty();
        }
        String sql = SELECT_BASE + "WHERE UPPER(h.numero_identification) = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, numeroIdentification.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Erreur findByNumero habilitation : {}", e.getMessage());
        }
        return Optional.empty();
    }

    @Override
    public List<HabilitationAgent> findAll() {
        List<HabilitationAgent> list = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY h.est_utilise ASC, h.id DESC";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapResultSet(rs));
            }
        } catch (SQLException e) {
            logger.error("Erreur findAll habilitations : {}", e.getMessage());
        }
        return list;
    }

    @Override
    public HabilitationAgent create(HabilitationAgent h) {
        String sql = "INSERT INTO habilitation_agent (numero_identification, role_attribue, id_service, est_utilise) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, h.getNumeroIdentification().trim().toUpperCase());
            ps.setString(2, h.getRoleAttribue().name());
            if (h.getIdService() != null && h.getIdService() > 0) {
                ps.setInt(3, h.getIdService());
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.setInt(4, h.isEstUtilise() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    h.setId(rs.getInt(1));
                }
            }
            return h;
        } catch (SQLException e) {
            logger.error("Erreur création habilitation : {}", e.getMessage());
            throw new RuntimeException("Impossible de créer ce numéro d'identification : " + e.getMessage(), e);
        }
    }

    @Override
    public boolean markAsUsed(String numeroIdentification, int idUtilisateur) {
        String sql = "UPDATE habilitation_agent SET est_utilise = 1, id_utilisateur = ? " +
                     "WHERE UPPER(numero_identification) = ? AND est_utilise = 0";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            ps.setString(2, numeroIdentification.trim().toUpperCase());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Erreur markAsUsed habilitation : {}", e.getMessage());
            return false;
        }
    }

    private HabilitationAgent mapResultSet(ResultSet rs) throws SQLException {
        HabilitationAgent h = new HabilitationAgent();
        h.setId(rs.getInt("id"));
        h.setNumeroIdentification(rs.getString("numero_identification"));
        try {
            h.setRoleAttribue(Role.valueOf(rs.getString("role_attribue")));
        } catch (Exception e) {
            h.setRoleAttribue(Role.AGENT);
        }
        int idSvc = rs.getInt("id_service");
        if (!rs.wasNull()) h.setIdService(idSvc);
        h.setNomService(rs.getString("nom_service"));
        h.setEstUtilise(rs.getInt("est_utilise") == 1);
        int idUser = rs.getInt("id_utilisateur");
        if (!rs.wasNull()) h.setIdUtilisateur(idUser);
        if (rs.getTimestamp("date_creation") != null) {
            h.setDateCreation(rs.getTimestamp("date_creation").toLocalDateTime());
        }
        return h;
    }
}
