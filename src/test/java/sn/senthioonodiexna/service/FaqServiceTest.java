package sn.senthioonodiexna.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import sn.senthioonodiexna.dao.FaqDao;
import sn.senthioonodiexna.model.Faq;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class FaqServiceTest {

    @Test
    @DisplayName("Filtrage de la FAQ par catégorie et création avec catégorie")
    void testFaqSearchByCategoryAndCreate() {
        MockFaqDao mockDao = new MockFaqDao();
        FaqService faqService = new FaqService(mockDao);

        faqService.createFaq("Entreprises et commerce", "Qu'est-ce que le NINEA ?", "Identifiant ANSD.", true, 7, 1);
        faqService.createFaq("Urbanisme et foncier", "Qu'est-ce que le titre foncier ?", "Titre DGID.", true, 12, 2);

        List<Faq> commerce = faqService.searchFaq(null, "Entreprises et commerce", null);
        assertEquals(1, commerce.size());
        assertEquals("Qu'est-ce que le NINEA ?", commerce.get(0).getQuestion());

        List<Faq> all = faqService.getPublishedFaq();
        assertEquals(2, all.size());
    }

    static class MockFaqDao implements FaqDao {
        List<Faq> faqs = new ArrayList<>();

        @Override
        public Faq create(Faq faq) {
            faq.setId(faqs.size() + 1);
            faqs.add(faq);
            return faq;
        }

        @Override public Optional<Faq> findById(int id) { return faqs.stream().filter(f -> f.getId() == id).findFirst(); }
        @Override public List<Faq> findAll() { return faqs; }
        @Override public List<Faq> findPublished() { return faqs.stream().filter(Faq::isPubliee).toList(); }
        @Override public List<Faq> search(String keyword, Integer idService) { return findPublished(); }
        @Override public boolean update(Faq faq) { return true; }
        @Override public boolean delete(int id) { return true; }
    }
}
