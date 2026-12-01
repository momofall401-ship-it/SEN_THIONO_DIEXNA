package sn.senthioonodiexna.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import sn.senthioonodiexna.config.AppSession;
import sn.senthioonodiexna.dao.ServiceDao;
import sn.senthioonodiexna.dao.impl.ServiceDaoImpl;
import sn.senthioonodiexna.model.Faq;
import sn.senthioonodiexna.model.Role;
import sn.senthioonodiexna.model.ServiceAdministratif;
import sn.senthioonodiexna.model.Utilisateur;
import sn.senthioonodiexna.service.DemarcheService;
import sn.senthioonodiexna.service.FaqService;
import sn.senthioonodiexna.util.AlertUtil;

import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.ResourceBundle;

public class FaqController implements Initializable {

    private static final String ALL_CATEGORIES = "Toutes les catégories";
    private static final String GENERAL_CATEGORY = "Général";

    @FXML private Button btnAddFaq;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> categoryFilterCombo;
    @FXML private FlowPane categoryTabsPane;
    @FXML private Label resultCountLabel;
    @FXML private VBox faqItemsContainer;

    private final FaqService faqService = new FaqService();
    private final ServiceDao serviceDao = new ServiceDaoImpl();

    private final Map<String, Button> categoryButtons = new LinkedHashMap<>();
    private boolean updatingFilter = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        checkPrivileges();
        setupCategoryFilter();
        buildCategoryChips();
        loadFaq();

        searchField.setOnAction(e -> handleSearch());
    }

    private void checkPrivileges() {
        boolean canManage = isCurrentUserManager();
        btnAddFaq.setVisible(canManage);
        btnAddFaq.setManaged(canManage);
    }

    private boolean isCurrentUserManager() {
        Utilisateur user = AppSession.getInstance().getCurrentUser();
        return user != null && (user.getRole() == Role.ADMIN || user.getRole() == Role.RESPONSABLE);
    }

    private List<String> getAllFaqCategories() {
        List<String> list = new ArrayList<>(DemarcheService.CATEGORIES_OFFICIELLES);
        list.add(GENERAL_CATEGORY);
        return list;
    }

    private void setupCategoryFilter() {
        List<String> items = new ArrayList<>();
        items.add(ALL_CATEGORIES);
        items.addAll(getAllFaqCategories());
        categoryFilterCombo.setItems(FXCollections.observableArrayList(items));
        categoryFilterCombo.setValue(ALL_CATEGORIES);
        categoryFilterCombo.setOnAction(e -> {
            if (!updatingFilter) {
                syncChipsWithCombo();
                loadFaq();
            }
        });
    }

    private void buildCategoryChips() {
        categoryTabsPane.getChildren().clear();
        categoryButtons.clear();

        addCategoryChip("Toutes", null);
        List<String> official = DemarcheService.CATEGORIES_OFFICIELLES;
        for (int i = 0; i < official.size(); i++) {
            String cat = official.get(i);
            addCategoryChip((i + 1) + ". " + cat, cat);
        }
        addCategoryChip(GENERAL_CATEGORY, GENERAL_CATEGORY);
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
            loadFaq();
        });
        String key = categoryValue != null ? categoryValue : ALL_CATEGORIES;
        categoryButtons.put(key, chip);
        categoryTabsPane.getChildren().add(chip);
    }

    private void syncChipsWithCombo() {
        String selected = categoryFilterCombo.getValue();
        String active = (selected == null || ALL_CATEGORIES.equals(selected)) ? null : selected;
        updateActiveChip(active);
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

    private void loadFaq() {
        faqItemsContainer.getChildren().clear();
        boolean canManage = isCurrentUserManager();

        String keyword = searchField.getText();
        String selectedCat = categoryFilterCombo.getValue();
        String categorie = (selectedCat != null && !ALL_CATEGORIES.equals(selectedCat)) ? selectedCat : null;

        List<Faq> list;
        if ((keyword != null && !keyword.isBlank()) || categorie != null) {
            list = faqService.searchFaq(keyword, categorie, null);
        } else {
            list = canManage ? faqService.getAllFaqForAdmin() : faqService.getPublishedFaq();
        }

        if (resultCountLabel != null) {
            resultCountLabel.setText(list.size() + " question(s)");
        }

        if (list.isEmpty()) {
            VBox emptyBox = new VBox(8);
            emptyBox.getStyleClass().add("card");
            emptyBox.setAlignment(Pos.CENTER);
            Label empty = new Label("Aucune question ne correspond à votre recherche.");
            empty.getStyleClass().add("text-muted");
            emptyBox.getChildren().add(empty);
            faqItemsContainer.getChildren().add(emptyBox);
            return;
        }

        // Organiser les questions par catégorie (les 5 catégories du catalogue puis Général)
        Map<String, List<Faq>> grouped = new LinkedHashMap<>();
        for (String cat : getAllFaqCategories()) {
            grouped.put(cat, new ArrayList<>());
        }
        for (Faq f : list) {
            String cat = (f.getCategorie() != null && !f.getCategorie().isBlank())
                    ? f.getCategorie() : GENERAL_CATEGORY;
            grouped.computeIfAbsent(cat, k -> new ArrayList<>()).add(f);
        }

        for (Map.Entry<String, List<Faq>> entry : grouped.entrySet()) {
            List<Faq> items = entry.getValue();
            if (items.isEmpty()) continue;

            HBox sectionHeader = new HBox(10);
            sectionHeader.setAlignment(Pos.CENTER_LEFT);
            sectionHeader.getStyleClass().add("category-section-header");

            Label catTitle = new Label(entry.getKey());
            catTitle.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label countBadge = new Label(items.size() + (items.size() > 1 ? " questions" : " question"));
            countBadge.getStyleClass().add("category-badge");

            sectionHeader.getChildren().addAll(catTitle, spacer, countBadge);
            faqItemsContainer.getChildren().add(sectionHeader);

            for (Faq f : items) {
                faqItemsContainer.getChildren().add(createFaqCard(f, canManage));
            }
        }
    }

    private VBox createFaqCard(Faq f, boolean canManage) {
        VBox card = new VBox(8);
        card.getStyleClass().add("card");

        HBox header = new HBox(10);
        header.setAlignment(Pos.CENTER_LEFT);

        Label qLabel = new Label("❓  " + f.getQuestion());
        qLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #0f172a;");
        qLabel.setWrapText(true);
        HBox.setHgrow(qLabel, Priority.ALWAYS);

        header.getChildren().add(qLabel);

        if (f.getCategorie() != null && !f.getCategorie().isBlank()) {
            Label catBadge = new Label(f.getCategorie());
            catBadge.getStyleClass().add("category-badge");
            header.getChildren().add(catBadge);
        }

        if (f.getNomService() != null) {
            Label svcBadge = new Label(f.getNomService());
            svcBadge.getStyleClass().add("status-badge");
            svcBadge.setStyle("-fx-background-color: #f1f5f9; -fx-text-fill: #475569;");
            header.getChildren().add(svcBadge);
        }

        if (canManage) {
            Button btnEdit = new Button("Modifier");
            btnEdit.getStyleClass().add("btn-outline");
            btnEdit.setStyle("-fx-font-size: 11px; -fx-padding: 2px 6px;");
            btnEdit.setOnAction(e -> showFaqDialog(f));

            Button btnDel = new Button("🗑️");
            btnDel.getStyleClass().add("btn-danger");
            btnDel.setStyle("-fx-font-size: 11px; -fx-padding: 2px 6px;");
            btnDel.setOnAction(e -> handleDeleteFaq(f));

            header.getChildren().addAll(btnEdit, btnDel);
        }

        Label aLabel = new Label(f.getReponse());
        aLabel.setWrapText(true);
        aLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #334155; -fx-line-spacing: 3px; -fx-padding: 4px 0 0 24px;");

        card.getChildren().addAll(header, new Separator(), aLabel);
        return card;
    }

    @FXML
    public void handleSearch() {
        loadFaq();
    }

    @FXML
    public void handleReset() {
        updatingFilter = true;
        searchField.clear();
        categoryFilterCombo.setValue(ALL_CATEGORIES);
        updatingFilter = false;
        updateActiveChip(null);
        loadFaq();
    }

    @FXML
    public void handleNewFaq() {
        showFaqDialog(null);
    }

    private void handleDeleteFaq(Faq f) {
        boolean confirm = AlertUtil.showConfirmation(
                "Suppression FAQ",
                "Supprimer cette question ?",
                "Êtes-vous sûr de vouloir supprimer cette question de la FAQ ?"
        );
        if (confirm) {
            faqService.deleteFaq(f.getId());
            loadFaq();
        }
    }

    private void showFaqDialog(Faq existing) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Ajouter une question FAQ" : "Modifier la question FAQ");

        ButtonType okBtn = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(okBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setStyle("-fx-padding: 20px;");

        ComboBox<String> catCombo = new ComboBox<>(FXCollections.observableArrayList(getAllFaqCategories()));
        catCombo.setEditable(true);
        catCombo.setValue(existing != null && existing.getCategorie() != null
                ? existing.getCategorie() : DemarcheService.CATEGORIES_OFFICIELLES.get(0));

        List<ServiceAdministratif> services = serviceDao.findAll();
        ComboBox<ServiceAdministratif> serviceCombo = new ComboBox<>();
        serviceCombo.getItems().add(null);
        serviceCombo.getItems().addAll(services);
        serviceCombo.setPromptText("Aucun service spécifique (optionnel)");
        if (existing != null && existing.getIdService() != null) {
            for (ServiceAdministratif s : services) {
                if (s.getId() == existing.getIdService()) {
                    serviceCombo.setValue(s);
                    break;
                }
            }
        }

        TextField qTf = new TextField(existing != null ? existing.getQuestion() : "");
        qTf.setPromptText("Question fréquente...");

        TextArea aTa = new TextArea(existing != null ? existing.getReponse() : "");
        aTa.setPromptText("Réponse officielle détaillée...");
        aTa.setPrefRowCount(4);

        CheckBox pubCb = new CheckBox("Publiée pour les citoyens");
        pubCb.setSelected(existing == null || existing.isPubliee());

        grid.add(new Label("Catégorie * :"), 0, 0);
        grid.add(catCombo, 1, 0);
        grid.add(new Label("Service associé :"), 0, 1);
        grid.add(serviceCombo, 1, 1);
        grid.add(new Label("Question * :"), 0, 2);
        grid.add(qTf, 1, 2);
        grid.add(new Label("Réponse * :"), 0, 3);
        grid.add(aTa, 1, 3);
        grid.add(pubCb, 1, 4);

        dialog.getDialogPane().setContent(grid);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == okBtn) {
            if (qTf.getText().isBlank() || aTa.getText().isBlank()) {
                AlertUtil.showError("Champs requis", "La question et la réponse sont obligatoires.");
                return;
            }
            String cat = (catCombo.getEditor().getText() != null && !catCombo.getEditor().getText().isBlank())
                    ? catCombo.getEditor().getText().trim() : GENERAL_CATEGORY;
            Integer idSvc = serviceCombo.getValue() != null ? serviceCombo.getValue().getId() : null;

            if (existing == null) {
                faqService.createFaq(cat, qTf.getText().trim(), aTa.getText().trim(), pubCb.isSelected(), idSvc, 1);
            } else {
                existing.setCategorie(cat);
                existing.setIdService(idSvc);
                existing.setQuestion(qTf.getText().trim());
                existing.setReponse(aTa.getText().trim());
                existing.setPubliee(pubCb.isSelected());
                faqService.updateFaq(existing);
            }
            loadFaq();
        }
    }
}
