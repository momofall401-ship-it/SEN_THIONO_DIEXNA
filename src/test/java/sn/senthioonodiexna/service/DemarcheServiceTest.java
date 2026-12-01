package sn.senthioonodiexna.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import sn.senthioonodiexna.model.Demarche;
import sn.senthioonodiexna.model.StatutPublication;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DemarcheServiceTest {

    @Test
    @DisplayName("Vérification des 5 catégories officielles du catalogue")
    void testOfficialCategoriesCountAndOrder() {
        assertEquals(5, DemarcheService.CATEGORIES_OFFICIELLES.size());
        assertEquals("Identité et documents personnels", DemarcheService.CATEGORIES_OFFICIELLES.get(0));
        assertEquals("État civil et certificats", DemarcheService.CATEGORIES_OFFICIELLES.get(1));
        assertEquals("Entreprises et commerce", DemarcheService.CATEGORIES_OFFICIELLES.get(2));
        assertEquals("Urbanisme et foncier", DemarcheService.CATEGORIES_OFFICIELLES.get(3));
        assertEquals("Transport et véhicules", DemarcheService.CATEGORIES_OFFICIELLES.get(4));
    }

    @Test
    @DisplayName("Filtrage des démarches publiées par catégorie")
    void testSearchDemarchesByCategorie() {
        DossierServiceTest.MockDemarcheDao mockDao = new DossierServiceTest.MockDemarcheDao();

        Demarche d1 = new Demarche(1, "Carte nationale d'identité", "Desc", "Cond", "15j", "Gratuit", 3, StatutPublication.PUBLIEE);
        d1.setCategorie("Identité et documents personnels");

        Demarche d2 = new Demarche(2, "Demande de NINEA", "Desc", "Cond", "48h", "Gratuit", 7, StatutPublication.PUBLIEE);
        d2.setCategorie("Entreprises et commerce");

        Demarche d3 = new Demarche(3, "Mutation de véhicule", "Desc", "Cond", "3j", "Variable", 4, StatutPublication.PUBLIEE);
        d3.setCategorie("Transport et véhicules");

        mockDao.demarches.addAll(List.of(d1, d2, d3));

        DemarcheService service = new DemarcheService(mockDao);

        List<Demarche> commerce = service.searchDemarches(null, "Entreprises et commerce", null);
        assertEquals(1, commerce.size());
        assertEquals("Demande de NINEA", commerce.get(0).getTitre());

        List<Demarche> all = service.searchDemarches(null, null, null);
        assertEquals(3, all.size());
    }
}
