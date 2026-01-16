package com.tp6.controller;

import com.tp6.dao.*;
import com.tp6.entity.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;
import java.time.LocalDate;

/**
 * Contrôleur principal qui gère le "Dashboard" JavaFX.
 *
 * Le but est de simuler la gestion complète de la base de données :
 *   - un onglet par table (Adherent, Departement, Livre, Gerant, Inscription)
 *   - formulaires d'ajout
 *   - boutons de modification / suppression avec boites de dialogue de confirmation.
 *
 * Dans une vraie application, on découperait ce contrôleur en plusieurs classes
 * et on utiliserait FXML. Ici, tout est dans une seule classe pour que le TP
 * reste simple à lire.
 */
public class DashboardController {

    // DAO (accès aux données)
    private final AdherentDao adherentDao = new AdherentDao();
    private final DepartementDao departementDao = new DepartementDao();
    private final LivreDao livreDao = new LivreDao();
    private final GerantDao gerantDao = new GerantDao();
    private final InscriptionDao inscriptionDao = new InscriptionDao();

    // Listes observables utilisées par les TableView
    private final ObservableList<Adherent> adherentData = FXCollections.observableArrayList();
    private final ObservableList<Departement> departementData = FXCollections.observableArrayList();
    private final ObservableList<Livre> livreData = FXCollections.observableArrayList();
    private final ObservableList<Gerant> gerantData = FXCollections.observableArrayList();
    private final ObservableList<Inscription> inscriptionData = FXCollections.observableArrayList();

    /**
     * Méthode appelée par MainApp pour construire la Scene principale.
     */
    public Scene createMainScene(Stage stage) {
        // Conteneur principal
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(10));

        // Titre en haut
        Label title = new Label("TP6 - Dashboard de gestion de la bibliothèque");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
        root.setTop(title);

        // Un TabPane au centre, avec un onglet par table
        TabPane tabPane = new TabPane();
        tabPane.getTabs().add(createAdherentTab());
        tabPane.getTabs().add(createDepartementTab());
        tabPane.getTabs().add(createLivreTab());
        tabPane.getTabs().add(createGerantTab());
        tabPane.getTabs().add(createInscriptionTab());

        root.setCenter(tabPane);

        // On charge les données depuis la BD
        refreshAllData();

        return new Scene(root);
    }

    /**
     * Recharge toutes les listes à partir de la base de données.
     */
    private void refreshAllData() {
        adherentData.setAll(adherentDao.findAll());
        departementData.setAll(departementDao.findAll());
        livreData.setAll(livreDao.findAll());
        gerantData.setAll(gerantDao.findAll());
        inscriptionData.setAll(inscriptionDao.findAll());
    }

    // ================================
    //  Onglet ADHERENT
    // ================================

    private Tab createAdherentTab() {
        Tab tab = new Tab("Adhérents");
        tab.setClosable(false);

        TableView<Adherent> table = new TableView<>(adherentData);

        // colonnes
        TableColumn<Adherent, Long> colId = new TableColumn<>("Id");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Adherent, String> colCin = new TableColumn<>("CIN");
        colCin.setCellValueFactory(new PropertyValueFactory<>("cin"));

        TableColumn<Adherent, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));

        TableColumn<Adherent, Integer> colAge = new TableColumn<>("Age");
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));

        TableColumn<Adherent, String> colProf = new TableColumn<>("Profession");
        colProf.setCellValueFactory(new PropertyValueFactory<>("profession"));

        table.getColumns().setAll(List.of(colId, colCin, colNom, colAge, colProf));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // Formulaire d'édition en bas
        TextField cinField = new TextField();
        TextField nomField = new TextField();
        TextField ageField = new TextField();
        TextField professionField = new TextField();

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        form.add(new Label("CIN:"), 0, 0);
        form.add(cinField, 1, 0);
        form.add(new Label("Nom:"), 0, 1);
        form.add(nomField, 1, 1);
        form.add(new Label("Age:"), 0, 2);
        form.add(ageField, 1, 2);
        form.add(new Label("Profession:"), 0, 3);
        form.add(professionField, 1, 3);

        Button addButton = new Button("Ajouter");
        Button updateButton = new Button("Modifier");
        Button deleteButton = new Button("Supprimer");

        HBox buttons = new HBox(10, addButton, updateButton, deleteButton);
        form.add(buttons, 1, 4);

        // Quand on sélectionne une ligne, on remplit le formulaire
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                cinField.setText(newSel.getCin());
                nomField.setText(newSel.getNom());
                ageField.setText(String.valueOf(newSel.getAge()));
                professionField.setText(newSel.getProfession());
            }
        });

        // Actions des boutons
        addButton.setOnAction(e -> {
            try {
                int age = Integer.parseInt(ageField.getText());
                Adherent a = new Adherent(cinField.getText(), nomField.getText(), age, professionField.getText());
                adherentDao.save(a);
                refreshAllData();
                clearAdherentForm(cinField, nomField, ageField, professionField);
            } catch (NumberFormatException ex) {
                showError("Age invalide", "Veuillez saisir un nombre entier pour l'âge.");
            }
        });

        updateButton.setOnAction(e -> {
            Adherent selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Aucune ligne sélectionnée", "Veuillez sélectionner un adhérent à modifier.");
                return;
            }
            if (!showConfirm("Confirmation", "Modifier cet adhérent ?")) {
                return;
            }
            try {
                selected.setCin(cinField.getText());
                selected.setNom(nomField.getText());
                selected.setAge(Integer.parseInt(ageField.getText()));
                selected.setProfession(professionField.getText());
                adherentDao.update(selected);
                refreshAllData();
            } catch (NumberFormatException ex) {
                showError("Age invalide", "Veuillez saisir un nombre entier pour l'âge.");
            }
        });

        deleteButton.setOnAction(e -> {
            Adherent selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Aucune ligne sélectionnée", "Veuillez sélectionner un adhérent à supprimer.");
                return;
            }
            if (!showConfirm("Confirmation", "Supprimer cet adhérent ?")) {
                return;
            }
            adherentDao.delete(selected);
            refreshAllData();
            clearAdherentForm(cinField, nomField, ageField, professionField);
        });

        VBox container = new VBox(10, table, form);
        container.setPadding(new Insets(10));
        tab.setContent(container);
        return tab;
    }

    private void clearAdherentForm(TextField cinField, TextField nomField, TextField ageField, TextField professionField) {
        cinField.clear();
        nomField.clear();
        ageField.clear();
        professionField.clear();
    }

    // ================================
    //  Onglet DEPARTEMENT
    // ================================

    private Tab createDepartementTab() {
        Tab tab = new Tab("Départements");
        tab.setClosable(false);

        TableView<Departement> table = new TableView<>(departementData);

        TableColumn<Departement, Long> colId = new TableColumn<>("Id");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Departement, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));

        TableColumn<Departement, String> colCat = new TableColumn<>("Catégorie");
        colCat.setCellValueFactory(new PropertyValueFactory<>("categorie"));

        table.getColumns().setAll(List.of(colId, colNom, colCat));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TextField nomField = new TextField();
        TextField catField = new TextField();

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        form.add(new Label("Nom:"), 0, 0);
        form.add(nomField, 1, 0);
        form.add(new Label("Catégorie:"), 0, 1);
        form.add(catField, 1, 1);

        Button addButton = new Button("Ajouter");
        Button updateButton = new Button("Modifier");
        Button deleteButton = new Button("Supprimer");

        HBox buttons = new HBox(10, addButton, updateButton, deleteButton);
        form.add(buttons, 1, 2);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                nomField.setText(newSel.getNom());
                catField.setText(newSel.getCategorie());
            }
        });

        addButton.setOnAction(e -> {
            Departement d = new Departement(nomField.getText(), catField.getText());
            departementDao.save(d);
            refreshAllData();
            nomField.clear();
            catField.clear();
        });

        updateButton.setOnAction(e -> {
            Departement selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Aucune ligne sélectionnée", "Veuillez sélectionner un département à modifier.");
                return;
            }
            if (!showConfirm("Confirmation", "Modifier ce département ?")) {
                return;
            }
            selected.setNom(nomField.getText());
            selected.setCategorie(catField.getText());
            departementDao.update(selected);
            refreshAllData();
        });

        deleteButton.setOnAction(e -> {
            Departement selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Aucune ligne sélectionnée", "Veuillez sélectionner un département à supprimer.");
                return;
            }
            if (!showConfirm("Confirmation", "Supprimer ce département ?")) {
                return;
            }
            departementDao.delete(selected);
            refreshAllData();
            nomField.clear();
            catField.clear();
        });

        VBox container = new VBox(10, table, form);
        container.setPadding(new Insets(10));
        tab.setContent(container);

        return tab;
    }

    // ================================
    //  Onglet LIVRE
    // ================================

    private Tab createLivreTab() {
        Tab tab = new Tab("Livres");
        tab.setClosable(false);

        TableView<Livre> table = new TableView<>(livreData);

        TableColumn<Livre, Long> colId = new TableColumn<>("Id");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Livre, String> colTitre = new TableColumn<>("Titre");
        colTitre.setCellValueFactory(new PropertyValueFactory<>("titre"));

        TableColumn<Livre, String> colAuteur = new TableColumn<>("Auteur");
        colAuteur.setCellValueFactory(new PropertyValueFactory<>("auteur"));

        TableColumn<Livre, String> colDep = new TableColumn<>("Département");
        colDep.setCellValueFactory(cellData ->
                javafx.beans.binding.Bindings.createObjectBinding(() -> {
                    Departement d = cellData.getValue().getDepartement();
                    return d != null ? d.getNom() : "";
                }));

        table.getColumns().setAll(List.of(colId, colTitre, colAuteur, colDep));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TextField titreField = new TextField();
        TextField auteurField = new TextField();
        ComboBox<Departement> departementCombo = new ComboBox<>(departementData);

        departementCombo.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Departement item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom());
            }
        });
        departementCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Departement item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom());
            }
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        form.add(new Label("Titre:"), 0, 0);
        form.add(titreField, 1, 0);
        form.add(new Label("Auteur:"), 0, 1);
        form.add(auteurField, 1, 1);
        form.add(new Label("Département:"), 0, 2);
        form.add(departementCombo, 1, 2);

        Button addButton = new Button("Ajouter");
        Button updateButton = new Button("Modifier");
        Button deleteButton = new Button("Supprimer");

        HBox buttons = new HBox(10, addButton, updateButton, deleteButton);
        form.add(buttons, 1, 3);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                titreField.setText(newSel.getTitre());
                auteurField.setText(newSel.getAuteur());
                departementCombo.setValue(newSel.getDepartement());
            }
        });

        addButton.setOnAction(e -> {
            Departement d = departementCombo.getValue();
            if (d == null) {
                showError("Département manquant", "Veuillez choisir un département.");
                return;
            }
            Livre l = new Livre(titreField.getText(), auteurField.getText(), d);
            livreDao.save(l);
            refreshAllData();
            titreField.clear();
            auteurField.clear();
            departementCombo.setValue(null);
        });

        updateButton.setOnAction(e -> {
            Livre selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Aucune ligne sélectionnée", "Veuillez sélectionner un livre à modifier.");
                return;
            }
            if (!showConfirm("Confirmation", "Modifier ce livre ?")) {
                return;
            }
            Departement d = departementCombo.getValue();
            if (d == null) {
                showError("Département manquant", "Veuillez choisir un département.");
                return;
            }
            selected.setTitre(titreField.getText());
            selected.setAuteur(auteurField.getText());
            selected.setDepartement(d);
            livreDao.update(selected);
            refreshAllData();
        });

        deleteButton.setOnAction(e -> {
            Livre selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Aucune ligne sélectionnée", "Veuillez sélectionner un livre à supprimer.");
                return;
            }
            if (!showConfirm("Confirmation", "Supprimer ce livre ?")) {
                return;
            }
            livreDao.delete(selected);
            refreshAllData();
            titreField.clear();
            auteurField.clear();
            departementCombo.setValue(null);
        });

        VBox container = new VBox(10, table, form);
        container.setPadding(new Insets(10));
        tab.setContent(container);

        return tab;
    }

    // ================================
    //  Onglet GERANT
    // ================================

    private Tab createGerantTab() {
        Tab tab = new Tab("Gérants");
        tab.setClosable(false);

        TableView<Gerant> table = new TableView<>(gerantData);

        TableColumn<Gerant, Long> colId = new TableColumn<>("Id");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Gerant, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));

        TableColumn<Gerant, String> colSexe = new TableColumn<>("Sexe");
        colSexe.setCellValueFactory(new PropertyValueFactory<>("sexe"));

        TableColumn<Gerant, String> colSpec = new TableColumn<>("Spécialité");
        colSpec.setCellValueFactory(new PropertyValueFactory<>("specialite"));

        TableColumn<Gerant, String> colDep = new TableColumn<>("Département");
        colDep.setCellValueFactory(cellData ->
                javafx.beans.binding.Bindings.createObjectBinding(() -> {
                    Departement d = cellData.getValue().getDepartement();
                    return d != null ? d.getNom() : "";
                }));

        table.getColumns().setAll(List.of(colId, colNom, colSexe, colSpec, colDep));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TextField nomField = new TextField();
        TextField sexeField = new TextField();
        TextField specField = new TextField();
        ComboBox<Departement> departementCombo = new ComboBox<>(departementData);

        departementCombo.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Departement item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom());
            }
        });
        departementCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Departement item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom());
            }
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        form.add(new Label("Nom:"), 0, 0);
        form.add(nomField, 1, 0);
        form.add(new Label("Sexe:"), 0, 1);
        form.add(sexeField, 1, 1);
        form.add(new Label("Spécialité:"), 0, 2);
        form.add(specField, 1, 2);
        form.add(new Label("Département:"), 0, 3);
        form.add(departementCombo, 1, 3);

        Button addButton = new Button("Ajouter");
        Button updateButton = new Button("Modifier");
        Button deleteButton = new Button("Supprimer");

        HBox buttons = new HBox(10, addButton, updateButton, deleteButton);
        form.add(buttons, 1, 4);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                nomField.setText(newSel.getNom());
                sexeField.setText(newSel.getSexe());
                specField.setText(newSel.getSpecialite());
                departementCombo.setValue(newSel.getDepartement());
            }
        });

        addButton.setOnAction(e -> {
            Departement d = departementCombo.getValue();
            if (d == null) {
                showError("Département manquant", "Veuillez choisir un département.");
                return;
            }
            Gerant g = new Gerant(nomField.getText(), sexeField.getText(), specField.getText(), d);
            gerantDao.save(g);
            refreshAllData();
            nomField.clear();
            sexeField.clear();
            specField.clear();
            departementCombo.setValue(null);
        });

        updateButton.setOnAction(e -> {
            Gerant selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Aucune ligne sélectionnée", "Veuillez sélectionner un gérant à modifier.");
                return;
            }
            if (!showConfirm("Confirmation", "Modifier ce gérant ?")) {
                return;
            }
            Departement d = departementCombo.getValue();
            if (d == null) {
                showError("Département manquant", "Veuillez choisir un département.");
                return;
            }
            selected.setNom(nomField.getText());
            selected.setSexe(sexeField.getText());
            selected.setSpecialite(specField.getText());
            selected.setDepartement(d);
            gerantDao.update(selected);
            refreshAllData();
        });

        deleteButton.setOnAction(e -> {
            Gerant selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Aucune ligne sélectionnée", "Veuillez sélectionner un gérant à supprimer.");
                return;
            }
            if (!showConfirm("Confirmation", "Supprimer ce gérant ?")) {
                return;
            }
            gerantDao.delete(selected);
            refreshAllData();
            nomField.clear();
            sexeField.clear();
            specField.clear();
            departementCombo.setValue(null);
        });

        VBox container = new VBox(10, table, form);
        container.setPadding(new Insets(10));
        tab.setContent(container);

        return tab;
    }

    // ================================
    //  Onglet INSCRIPTION
    // ================================

    private Tab createInscriptionTab() {
        Tab tab = new Tab("Inscriptions");
        tab.setClosable(false);

        TableView<Inscription> table = new TableView<>(inscriptionData);

        TableColumn<Inscription, String> colAdherent = new TableColumn<>("Adhérent");
        colAdherent.setCellValueFactory(cellData ->
                javafx.beans.binding.Bindings.createObjectBinding(() -> {
                    Adherent a = cellData.getValue().getAdherent();
                    return a != null ? a.getNom() : "";
                }));

        TableColumn<Inscription, String> colDepartement = new TableColumn<>("Département");
        colDepartement.setCellValueFactory(cellData ->
                javafx.beans.binding.Bindings.createObjectBinding(() -> {
                    Departement d = cellData.getValue().getDepartement();
                    return d != null ? d.getNom() : "";
                }));

        TableColumn<Inscription, LocalDate> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateInscription"));

        table.getColumns().setAll(List.of(colAdherent, colDepartement, colDate));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        ComboBox<Adherent> adherentCombo = new ComboBox<>(adherentData);
        ComboBox<Departement> departementCombo = new ComboBox<>(departementData);
        DatePicker datePicker = new DatePicker(LocalDate.now());

        adherentCombo.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Adherent item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom());
            }
        });
        adherentCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Adherent item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom());
            }
        });

        departementCombo.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Departement item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom());
            }
        });
        departementCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Departement item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getNom());
            }
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        form.add(new Label("Adhérent:"), 0, 0);
        form.add(adherentCombo, 1, 0);
        form.add(new Label("Département:"), 0, 1);
        form.add(departementCombo, 1, 1);
        form.add(new Label("Date:"), 0, 2);
        form.add(datePicker, 1, 2);

        Button addButton = new Button("Ajouter");
        Button updateButton = new Button("Modifier");
        Button deleteButton = new Button("Supprimer");

        HBox buttons = new HBox(10, addButton, updateButton, deleteButton);
        form.add(buttons, 1, 3);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null) {
                adherentCombo.setValue(newSel.getAdherent());
                departementCombo.setValue(newSel.getDepartement());
                datePicker.setValue(newSel.getDateInscription());
            }
        });

        addButton.setOnAction(e -> {
            Adherent a = adherentCombo.getValue();
            Departement d = departementCombo.getValue();
            LocalDate date = datePicker.getValue();

            if (a == null || d == null || date == null) {
                showError("Formulaire incomplet", "Veuillez choisir un adhérent, un département et une date.");
                return;
            }

            Inscription inscription = new Inscription(d, a, date);
            inscriptionDao.save(inscription);
            refreshAllData();
            adherentCombo.setValue(null);
            departementCombo.setValue(null);
            datePicker.setValue(LocalDate.now());
        });

        updateButton.setOnAction(e -> {
            Inscription selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Aucune ligne sélectionnée", "Veuillez sélectionner une inscription à modifier.");
                return;
            }
            if (!showConfirm("Confirmation", "Modifier cette inscription ?")) {
                return;
            }

            Adherent a = adherentCombo.getValue();
            Departement d = departementCombo.getValue();
            LocalDate date = datePicker.getValue();

            if (a == null || d == null || date == null) {
                showError("Formulaire incomplet", "Veuillez choisir un adhérent, un département et une date.");
                return;
            }

            selected.setAdherent(a);
            selected.setDepartement(d);
            selected.setDateInscription(date);
            selected.setId(new InscriptionId(d.getId(), a.getId()));
            inscriptionDao.update(selected);
            refreshAllData();
        });

        deleteButton.setOnAction(e -> {
            Inscription selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Aucune ligne sélectionnée", "Veuillez sélectionner une inscription à supprimer.");
                return;
            }
            if (!showConfirm("Confirmation", "Supprimer cette inscription ?")) {
                return;
            }
            inscriptionDao.delete(selected);
            refreshAllData();
        });

        VBox container = new VBox(10, table, form);
        container.setPadding(new Insets(10));
        tab.setContent(container);

        return tab;
    }

    // ================================
    //  Méthodes utilitaires pour les boites de dialogue
    // ================================

    /**
     * Affiche une boite de dialogue d'erreur.
     */
    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Affiche une boite de confirmation.
     * Retourne true si l'utilisateur clique sur OK.
     */
    private boolean showConfirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait().filter(buttonType -> buttonType == ButtonType.OK).isPresent();
    }
}
