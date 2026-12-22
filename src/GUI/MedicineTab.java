package src.GUI;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import src.model.Medicine;
import src.repository.CsvRepository;

import java.io.IOException;

public class MedicineTab extends Tab {
    private final CsvRepository<Medicine> repo;
    private final ObservableList<Medicine> medicines;
    private final Runnable onDataChanged;

    private final TextField codeField = new TextField();
    private final TextField nameField = new TextField();
    private final TextField priceField = new TextField();
    private final TextField levelField = new TextField();
    private final TextField stockField = new TextField();
    private final TableView<Medicine> table = new TableView<>();

    public MedicineTab(CsvRepository<Medicine> repo, ObservableList<Medicine> medicines, Runnable onDataChanged) {
        super("Medicines");
        this.repo = repo;
        this.medicines = medicines;
        this.onDataChanged = onDataChanged;
        setClosable(false);
        setContent(buildLayout());
    }

    private HBox buildLayout() {
        TextField searchField = new TextField();
        searchField.setPromptText("Search by code or name...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button reloadBtn = new Button("Reload CSV");
        reloadBtn.getStyleClass().add("btn-secondary");
        reloadBtn.setOnAction(e -> reloadFromCsv());

        HBox topBar = new HBox(10, searchField, reloadBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);

        FilteredList<Medicine> filtered = new FilteredList<>(medicines, m -> true);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            String q = newVal == null ? "" : newVal.trim().toLowerCase();
            filtered.setPredicate(m -> q.isEmpty()
                    || m.getCode().toLowerCase().contains(q)
                    || m.getName().toLowerCase().contains(q));
        });

        setupTable(filtered);
        VBox.setVgrow(table, Priority.ALWAYS);

        VBox leftPane = new VBox(10, topBar, table);
        leftPane.getStyleClass().add("card-pane");
        HBox.setHgrow(leftPane, Priority.ALWAYS);

        VBox formPane = buildForm();

        HBox root = new HBox(14, leftPane, formPane);
        root.setPadding(new Insets(14));
        return root;
    }

    private void setupTable(FilteredList<Medicine> filtered) {
        table.setItems(filtered);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Medicine, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCode()));

        TableColumn<Medicine, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));

        TableColumn<Medicine, Number> priceCol = new TableColumn<>("Unit Price");
        priceCol.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getUnitPrice()));

        TableColumn<Medicine, Number> levelCol = new TableColumn<>("Reorder Level");
        levelCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getLevel()));

        TableColumn<Medicine, Number> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStock()));

        TableColumn<Medicine, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> {
            Medicine m = d.getValue();
            return new SimpleStringProperty(m.getStock() <= m.getLevel() ? "LOW STOCK" : "OK");
        });

        table.getColumns().addAll(codeCol, nameCol, priceCol, levelCol, stockCol, statusCol);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, selected) -> {
            if (selected != null) {
                populateForm(selected);
            }
        });
    }

    private VBox buildForm() {
        Label title = new Label("Manage Medicine");
        title.getStyleClass().add("section-title");

        codeField.setPromptText("e.g. MED01");
        nameField.setPromptText("e.g. Paracetamol");
        priceField.setPromptText("e.g. 25.0");
        levelField.setPromptText("e.g. 20");
        stockField.setPromptText("e.g. 100");

        Button addBtn = new Button("Add");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> handleCreate());

        Button updateBtn = new Button("Update");
        updateBtn.getStyleClass().add("btn-secondary");
        updateBtn.setOnAction(e -> handleUpdate());

        Button deleteBtn = new Button("Delete");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setOnAction(e -> handleDelete());

        Button clearBtn = new Button("Clear");
        clearBtn.getStyleClass().add("btn-secondary");
        clearBtn.setOnAction(e -> clearForm());

        HBox row1 = new HBox(8, addBtn, updateBtn);
        HBox row2 = new HBox(8, deleteBtn, clearBtn);
        addBtn.setMaxWidth(Double.MAX_VALUE);
        updateBtn.setMaxWidth(Double.MAX_VALUE);
        deleteBtn.setMaxWidth(Double.MAX_VALUE);
        clearBtn.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(addBtn, Priority.ALWAYS);
        HBox.setHgrow(updateBtn, Priority.ALWAYS);
        HBox.setHgrow(deleteBtn, Priority.ALWAYS);
        HBox.setHgrow(clearBtn, Priority.ALWAYS);

        VBox form = new VBox(8,
                title,
                UiHelper.fieldLabel("Code"), codeField,
                UiHelper.fieldLabel("Name"), nameField,
                UiHelper.fieldLabel("Unit Price"), priceField,
                UiHelper.fieldLabel("Reorder Level"), levelField,
                UiHelper.fieldLabel("Stock"), stockField,
                row1, row2
        );
        form.getStyleClass().add("card-pane");
        form.setPrefWidth(270);
        return form;
    }

    private void handleCreate() {
        try {
            String code = codeField.getText().trim();
            boolean exists = medicines.stream().anyMatch(m -> m.getCode().equalsIgnoreCase(code));
            if (exists) {
                UiHelper.showError("Duplicate Code", "A medicine with code '" + code + "' already exists.");
                return;
            }
            Medicine med = new Medicine(
                    code,
                    nameField.getText(),
                    Double.parseDouble(priceField.getText().trim()),
                    Integer.parseInt(levelField.getText().trim()),
                    Integer.parseInt(stockField.getText().trim())
            );
            medicines.add(med);
            saveToCsv();
            clearForm();
        } catch (NumberFormatException ex) {
            UiHelper.showError("Invalid Number", "Price, Reorder Level, and Stock must be valid numbers.");
        } catch (IllegalArgumentException ex) {
            UiHelper.showError("Validation Error", ex.getMessage());
        }
    }

    private void handleUpdate() {
        Medicine selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiHelper.showError("No Selection", "Select a medicine from the table to update.");
            return;
        }
        try {
            selected.setName(nameField.getText());
            selected.setUnitPrice(Double.parseDouble(priceField.getText().trim()));
            selected.setLevel(Integer.parseInt(levelField.getText().trim()));
            selected.setStock(Integer.parseInt(stockField.getText().trim()));
            table.refresh();
            saveToCsv();
        } catch (NumberFormatException ex) {
            UiHelper.showError("Invalid Number", "Price, Reorder Level, and Stock must be valid numbers.");
        } catch (IllegalArgumentException ex) {
            UiHelper.showError("Validation Error", ex.getMessage());
        }
    }

    private void handleDelete() {
        Medicine selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiHelper.showError("No Selection", "Select a medicine from the table to delete.");
            return;
        }
        if (UiHelper.confirm("Delete Medicine", "Delete " + selected.getName() + " (" + selected.getCode() + ")?")) {
            medicines.remove(selected);
            saveToCsv();
            clearForm();
        }
    }

    private void populateForm(Medicine m) {
        codeField.setText(m.getCode());
        codeField.setDisable(true);
        nameField.setText(m.getName());
        priceField.setText(String.valueOf(m.getUnitPrice()));
        levelField.setText(String.valueOf(m.getLevel()));
        stockField.setText(String.valueOf(m.getStock()));
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        codeField.clear();
        codeField.setDisable(false);
        nameField.clear();
        priceField.clear();
        levelField.clear();
        stockField.clear();
    }

    private void saveToCsv() {
        try {
            repo.save(medicines);
            onDataChanged.run();
        } catch (IOException ex) {
            UiHelper.showError("Save Failed", "Could not write medicine.csv: " + ex.getMessage());
        }
    }

    private void reloadFromCsv() {
        try {
            medicines.setAll(repo.load());
            clearForm();
            onDataChanged.run();
            UiHelper.showInfo("Reloaded", "Loaded " + medicines.size() + " medicines (skipped " + repo.getSkippedCount() + " bad rows).");
        } catch (IOException ex) {
            UiHelper.showError("Load Failed", "Could not read medicine.csv: " + ex.getMessage());
        }
    }

    public void refreshTable() {
        table.refresh();
    }
}
