package sn.senthioonodiexna.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import sn.senthioonodiexna.config.AppSession;
import sn.senthioonodiexna.dao.ServiceDao;
import sn.senthioonodiexna.dao.impl.ServiceDaoImpl;
import sn.senthioonodiexna.model.Demarche;
import sn.senthioonodiexna.model.ServiceAdministratif;
import sn.senthioonodiexna.service.DemarcheService;
import sn.senthioonodiexna.service.PdfExportService;
import sn.senthioonodiexna.util.ViewNavigator;

import java.net.URL;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;

public class CatalogueController implements Initializable {

    private static final String ALL_CATEGORIES = "Toutes les catégories";

    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilterCombo;
    @FXML private ComboBox<ServiceAdministratif> serviceFilterCombo;
    @FXML private FlowPane categoryTabsPane;
    @FXML private Label resultCountLabel;
    @FXML private VBox categoriesContainer;

    private final DemarcheService demarcheService = new DemarcheService();
    private final ServiceDao serviceDao = new ServiceDaoImpl();
    private final PdfExportService pdfExportService = new PdfExportService();

    private final Map<String, Button> categoryButtons = new LinkedHashMap<>();
    private boolean updatingFilter = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (!AppSession.getInstance().isLoggedIn()) {
            Platform.runLater(() ->
                    ViewNavigator.switchScene("/fxml/login.fxml", "Sen Thioono Diexna — Connexion", 960, 660));
            return;
        }
        setupCategoryFilter();
        setupServiceFilter();
        buildCategoryChips();
        loadDemarches(null, null, null);

        searchField.setOnAction(e -> handleSearch());
    }

    public void setSearchQuery(String query) {
        searchField.setText(query);
        handleSearch();
    }

    private void setupCategoryFilter() {
        List<String> items = new ArrayList<>();
        items.add(ALL_CATEGORIES);
        items.addAll(DemarcheService.CATEGORIES_OFFICIELLES);
        categoryFilterCombo.setItems(FXCollections.observableArrayList(items));
        categoryFilterCombo.setValue(ALL_CATEGORIES);
        categoryFilterCombo.setOnAction(e -> {
            if (!updatingFilter) {
                syncChipsWithCombo();
                handleSearch();
            }
        });
    }

    private void setupServiceFilter() {
        List<ServiceAdministratif> services = serviceDao.findAll();
        serviceFilterCombo.setItems(FXCollections.observableArrayList(services));
        serviceFilterCombo.setOnAction(e -> {
            if (!updatingFilter) {
                handleSearch();
            }
        });
    }

    private void buildCategoryChips() {
        categoryTabsPane.getChildren().clear();
        categoryButtons.clear();

        addCategoryChip("Toutes", null);
        List<String> categories = DemarcheService.CATEGORIES_OFFICIELLES;
        for (int i = 0; i < categories.size(); i++) {
            String cat = categories.get(i);
            addCategoryChip((i + 1) + ". " + cat, cat);
        }
        updateActiveChip(null);
    }

    private void addCategoryChip(String label, String categoryValue) {
        Button chip = new Button(label);
        chip.getStyleClass().add("category-chip");
        chip.setOnAction(e -> {
            updatingFilter = true;
            categoryFilterCombo.setValue(categoryValue != null ? categoryValue : ALL_CATEGORIES);
            updatingFilter = false;
            updateActiveChip(categoryValue);
            handleSearch();
        });
        String key = categoryValue != null ? categoryValue : ALL_CATEGORIES;
        categoryButtons.put(key, chip);
        categoryTabsPane.getChildren().add(chip);
    }

    private void syncChipsWithCombo() {
        String selected = categoryFilterCombo.getValue();
        String activeCategory = (selected == null || ALL_CATEGORIES.equals(selected)) ? null : selected;
        updateActiveChip(activeCategory);
    }

    private void updateActiveChip(String activeCategory) {
        String targetKey = activeCategory != null ? activeCategory : ALL_CATEGORIES;
        for (Map.Entry<String, Button> entry : categoryButtons.entrySet()) {
            Button btn = entry.getValue();
            btn.getStyleClass().remove("category-chip-active");
            if (entry.getKey().equals(targetKey)) {
                btn.getStyleClass().add("category-chip-active");
            }
        }
    }

    @FXML
    public void handleSearch() {
        String keyword = searchField.getText();
        String selectedCat = categoryFilterCombo.getValue();
        String categorie = (selectedCat != null && !ALL_CATEGORIES.equals(selectedCat)) ? selectedCat : null;
        ServiceAdministratif selectedService = serviceFilterCombo.getValue();
        Integer serviceId = (selectedService != null) ? selectedService.getId() : null;

        loadDemarches(keyword, categorie, serviceId);
    }

    @FXML
    public void handleReset() {
        updatingFilter = true;
        searchField.clear();
        categoryFilterCombo.setValue(ALL_CATEGORIES);
        serviceFilterCombo.setValue(null);
        updatingFilter = false;
        updateActiveChip(null);
        loadDemarches(null, null, null);
    }

    private void loadDemarches(String keyword, String categorie, Integer serviceId) {
        categoriesContainer.getChildren().clear();
        List<Demarche> list = demarcheService.searchDemarches(keyword, categorie, serviceId);

        resultCountLabel.setText(list.size() + " démarche(s) disponible(s)");

        if (list.isEmpty()) {
            VBox emptyBox = new VBox(8);
            emptyBox.getStyleClass().add("card");
            emptyBox.setAlignment(Pos.CENTER);
            Label empty = new Label("Aucune démarche ne correspond à vos critères de recherche.");
            empty.getStyleClass().add("text-muted");
            emptyBox.getChildren().add(empty);
            categoriesContainer.getChildren().add(emptyBox);
            return;
        }

        // Organiser les démarches selon l'ordre officiel des 5 catégories
        Map<String, List<Demarche>> grouped = new LinkedHashMap<>();
        for (String officialCat : DemarcheService.CATEGORIES_OFFICIELLES) {
            grouped.put(officialCat, new ArrayList<>());
        }
        for (Demarche d : list) {
            String cat = (d.getCategorie() != null && !d.getCategorie().isBlank())
                    ? d.getCategorie()
                    : DemarcheService.CATEGORIES_OFFICIELLES.get(0);
            grouped.computeIfAbsent(cat, k -> new ArrayList<>()).add(d);
        }

        int categoryNumber = 0;
        for (Map.Entry<String, List<Demarche>> entry : grouped.entrySet()) {
            categoryNumber++;
            List<Demarche> items = entry.getValue();
            if (items.isEmpty()) {
                continue;
            }

            // Catégorie 1 triée alphabétiquement pour correspondre exactement à l'ordre officiel
            if (DemarcheService.CATEGORIES_OFFICIELLES.get(0).equals(entry.getKey())) {
                items.sort(Comparator.comparing(Demarche::getTitre, String.CASE_INSENSITIVE_ORDER));
            }

            categoriesContainer.getChildren().add(buildCategorySection(categoryNumber, entry.getKey(), items));
        }
    }

    private VBox buildCategorySection(int index, String categoryName, List<Demarche> items) {
        VBox section = new VBox(14);

        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("category-section-header");

        String prefix = index <= DemarcheService.CATEGORIES_OFFICIELLES.size()
                ? "Catégorie " + index + " : "
                : "";
        Label catTitle = new Label(prefix + categoryName);
        catTitle.getStyleClass().add("title-medium");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label countBadge = new Label(items.size() + (items.size() > 1 ? " démarches" : " démarche"));
        countBadge.getStyleClass().add("category-badge");

        header.getChildren().addAll(catTitle, spacer, countBadge);

        FlowPane cardsPane = new FlowPane(16, 16);
        for (Demarche d : items) {
            cardsPane.getChildren().add(createCard(d));
        }
        sn.senthioonodiexna.util.TransitionUtil.animateCardAppear(cardsPane.getChildren());

        section.getChildren().addAll(header, cardsPane);
        return section;
    }

    private VBox createCard(Demarche d) {
        VBox card = new VBox(10);
        card.getStyleClass().addAll("card", "card-hover");
        card.setPrefWidth(300);

        Label catBadge = new Label(d.getCategorie() != null ? d.getCategorie() : "Démarche");
        catBadge.getStyleClass().add("category-badge");

        Label title = new Label(d.getTitre());
        title.getStyleClass().add("text-heading");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 15px;");
        title.setWrapText(true);

        Label service = new Label(d.getNomService() + " (" + d.getNomAdministration() + ")");
        service.getStyleClass().add("text-muted");
        service.setWrapText(true);

        String descShort = d.getDescription();
        if (descShort != null && descShort.length() > 130) {
            descShort = descShort.substring(0, 127) + "...";
        }
        Label desc = new Label(descShort);
        desc.setWrapText(true);
        desc.getStyleClass().add("body-text");
        desc.setStyle("-fx-font-size: 12px;");

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        HBox meta = new HBox(12);
        Label frais = new Label("💰 " + (d.getFraisIndicatifs() != null ? d.getFraisIndicatifs() : "Gratuit"));
        frais.getStyleClass().add("text-primary-accent");
        frais.setStyle("-fx-font-size: 11px; -fx-font-weight: bold;");
        frais.setWrapText(true);

        Label delai = new Label("⏱️ " + (d.getDelaiEstime() != null ? d.getDelaiEstime() : "-"));
        delai.getStyleClass().add("text-muted");
        delai.setStyle("-fx-font-size: 11px;");
        meta.getChildren().addAll(frais, delai);

        HBox actions = new HBox(8);
        Button btnView = new Button("Consulter & Préparer");
        btnView.getStyleClass().add("btn-primary");
        btnView.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(btnView, Priority.ALWAYS);
        btnView.setOnAction(e -> openDemarcheDetail(d));

        Button btnPdf = new Button("📄 PDF");
        btnPdf.getStyleClass().add("btn-outline");
        btnPdf.setOnAction(e -> pdfExportService.exportDemarcheSummary(d, ViewNavigator.getPrimaryStage()));

        actions.getChildren().addAll(btnView, btnPdf);

        card.getChildren().addAll(catBadge, title, service, desc, spacer, meta, new Separator(), actions);
        return card;
    }

    private void openDemarcheDetail(Demarche d) {
        ViewNavigator.loadContent("/fxml/demarche_detail.fxml", (DemarcheDetailController ctrl) -> ctrl.setDemarche(d));
    }
}
