package src.GUI;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import src.model.Batch;
import src.repository.CsvRepository;

import java.io.IOException;
import java.time.LocalDate;

public class BatchesTab extends Tab {
    private final CsvRepository<Batch> repo;
    private final ObservableList<Batch> batches;
    private final Runnable onDataChanged;

    private final TextField batchIdField = new TextField();
    private final TextField medCodeField = new TextField();
    private final TextField qtyField = new TextField();
    private final DatePicker expiryPicker = new DatePicker(LocalDate.now().plusMonths(6));
    private final TableView<Batch> table = new TableView<>();

    public BatchesTab(CsvRepository<Batch> repo, ObservableList<Batch> batches, Runnable onDataChanged) {
        super("Batches");
        this.repo = repo;
        this.batches = batches;
        this.onDataChanged = onDataChanged;
        setClosable(false);
        setContent(buildLayout());
    }

    private HBox buildLayout() {
        TextField searchField = new TextField();
        searchField.setPromptText("Search by Batch ID or Medicine Code...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button reloadBtn = new Button("Reload CSV");
        reloadBtn.getStyleClass().add("btn-secondary");
        reloadBtn.setOnAction(e -> reloadFromCsv());

        HBox topBar = new HBox(10, searchField, reloadBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);

        FilteredList<Batch> filtered = new FilteredList<>(batches, b -> true);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            String q = newVal == null ? "" : newVal.trim().toLowerCase();
            filtered.setPredicate(b -> q.isEmpty()
                    || b.getBatchId().toLowerCase().contains(q)
                    || b.getMedicineCode().toLowerCase().contains(q));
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

    private void setupTable(FilteredList<Batch> filtered) {
        table.setItems(filtered);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Batch, String> idCol = new TableColumn<>("Batch ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBatchId()));

        TableColumn<Batch, String> medCol = new TableColumn<>("Medicine Code");
        medCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMedicineCode()));

        TableColumn<Batch, Number> qtyCol = new TableColumn<>("Quantity");
        qtyCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantity()));

        TableColumn<Batch, LocalDate> expCol = new TableColumn<>("Expiry Date");
        expCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getExpiry()));

        table.getColumns().addAll(idCol, medCol, qtyCol, expCol);

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, selected) -> {
            if (selected != null) {
                populateForm(selected);
            }
        });
    }

    private VBox buildForm() {
        Label title = new Label("Manage Batch");
        title.getStyleClass().add("section-title");

        batchIdField.setPromptText("e.g. B002");
        medCodeField.setPromptText("e.g. MED01");
        qtyField.setPromptText("e.g. 50");
        expiryPicker.setMaxWidth(Double.MAX_VALUE);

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
                UiHelper.fieldLabel("Batch ID"), batchIdField,
                UiHelper.fieldLabel("Medicine Code"), medCodeField,
                UiHelper.fieldLabel("Quantity"), qtyField,
                UiHelper.fieldLabel("Expiry Date"), expiryPicker,
                row1, row2
        );
        form.getStyleClass().add("card-pane");
        form.setPrefWidth(270);
        return form;
    }

    private void handleCreate() {
        try {
            String id = batchIdField.getText().trim();
            boolean exists = batches.stream().anyMatch(b -> b.getBatchId().equalsIgnoreCase(id));
            if (exists) {
                UiHelper.showError("Duplicate Batch ID", "Batch '" + id + "' already exists.");
                return;
            }
            Batch batch = new Batch(
                    id,
                    medCodeField.getText(),
                    Integer.parseInt(qtyField.getText().trim()),
                    expiryPicker.getValue()
            );
            batches.add(batch);
            saveToCsv();
            clearForm();
        } catch (NumberFormatException ex) {
            UiHelper.showError("Invalid Number", "Quantity must be a valid integer.");
        } catch (IllegalArgumentException ex) {
            UiHelper.showError("Validation Error", ex.getMessage());
        }
    }

    private void handleUpdate() {
        Batch selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiHelper.showError("No Selection", "Select a batch from the table to update.");
            return;
        }
        try {
            selected.setQuantity(Integer.parseInt(qtyField.getText().trim()));
            selected.setExpiry(expiryPicker.getValue());
            table.refresh();
            saveToCsv();
        } catch (NumberFormatException ex) {
            UiHelper.showError("Invalid Number", "Quantity must be a valid integer.");
        } catch (IllegalArgumentException ex) {
            UiHelper.showError("Validation Error", ex.getMessage());
        }
    }

    private void handleDelete() {
        Batch selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiHelper.showError("No Selection", "Select a batch from the table to delete.");
            return;
        }
        if (UiHelper.confirm("Delete Batch", "Delete batch " + selected.getBatchId() + "?")) {
            batches.remove(selected);
            saveToCsv();
            clearForm();
        }
    }

    private void populateForm(Batch b) {
        batchIdField.setText(b.getBatchId());
        batchIdField.setDisable(true);
        medCodeField.setText(b.getMedicineCode());
        medCodeField.setDisable(true);
        qtyField.setText(String.valueOf(b.getQuantity()));
        expiryPicker.setValue(b.getExpiry());
    }

    private void clearForm() {
        table.getSelectionModel().clearSelection();
        batchIdField.clear();
        batchIdField.setDisable(false);
        medCodeField.clear();
        medCodeField.setDisable(false);
        qtyField.clear();
        expiryPicker.setValue(LocalDate.now().plusMonths(6));
    }

    private void saveToCsv() {
        try {
            repo.save(batches);
            onDataChanged.run();
        } catch (IOException ex) {
            UiHelper.showError("Save Failed", "Could not write batches.csv: " + ex.getMessage());
        }
    }

    private void reloadFromCsv() {
        try {
            batches.setAll(repo.load());
            clearForm();
            onDataChanged.run();
            UiHelper.showInfo("Reloaded", "Loaded " + batches.size() + " batches (skipped " + repo.getSkippedCount() + " bad rows).");
        } catch (IOException ex) {
            UiHelper.showError("Load Failed", "Could not read batches.csv: " + ex.getMessage());
        }
    }
}
