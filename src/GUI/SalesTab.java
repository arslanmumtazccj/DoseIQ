package src.GUI;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;
import src.exception.InsufficientStockException;
import src.model.Medicine;
import src.model.Sale;
import src.repository.CsvRepository;

import java.io.IOException;
import java.time.LocalDate;

public class SalesTab extends Tab {
    private final CsvRepository<Sale> saleRepo;
    private final CsvRepository<Medicine> medRepo;
    private final ObservableList<Sale> sales;
    private final ObservableList<Medicine> medicines;
    private final Runnable onDataChanged;

    private final TextField saleIdField = new TextField();
    private final ComboBox<Medicine> medBox = new ComboBox<>();
    private final TextField qtyField = new TextField();
    private final TextField priceField = new TextField();
    private final DatePicker datePicker = new DatePicker(LocalDate.now());
    private final TableView<Sale> table = new TableView<>();

    public SalesTab(
            CsvRepository<Sale> saleRepo,
            CsvRepository<Medicine> medRepo,
            ObservableList<Sale> sales,
            ObservableList<Medicine> medicines,
            Runnable onDataChanged) {
        super("Sales");
        this.saleRepo = saleRepo;
        this.medRepo = medRepo;
        this.sales = sales;
        this.medicines = medicines;
        this.onDataChanged = onDataChanged;
        setClosable(false);
        setContent(buildLayout());
    }

    private HBox buildLayout() {
        TextField searchField = new TextField();
        searchField.setPromptText("Search by Sale ID or Medicine Code...");
        HBox.setHgrow(searchField, Priority.ALWAYS);

        Button reloadBtn = new Button("Reload CSV");
        reloadBtn.getStyleClass().add("btn-secondary");
        reloadBtn.setOnAction(e -> reloadFromCsv());

        HBox topBar = new HBox(10, searchField, reloadBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);

        FilteredList<Sale> filtered = new FilteredList<>(sales, s -> true);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            String q = newVal == null ? "" : newVal.trim().toLowerCase();
            filtered.setPredicate(s -> q.isEmpty()
                    || s.getSaleId().toLowerCase().contains(q)
                    || s.getMedicineCode().toLowerCase().contains(q));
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

    private void setupTable(FilteredList<Sale> filtered) {
        table.setItems(filtered);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        TableColumn<Sale, String> idCol = new TableColumn<>("Sale ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSaleId()));

        TableColumn<Sale, String> medCol = new TableColumn<>("Medicine Code");
        medCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMedicineCode()));

        TableColumn<Sale, Number> qtyCol = new TableColumn<>("Quantity");
        qtyCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantity()));

        TableColumn<Sale, Number> priceCol = new TableColumn<>("Total Price");
        priceCol.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getPrice()));

        TableColumn<Sale, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getDate()));

        table.getColumns().addAll(idCol, medCol, qtyCol, priceCol, dateCol);
    }

    private VBox buildForm() {
        Label title = new Label("Record Sale");
        title.getStyleClass().add("section-title");

        saleIdField.setPromptText("e.g. S002");
        qtyField.setPromptText("e.g. 2");
        priceField.setPromptText("Auto-calculated");
        datePicker.setMaxWidth(Double.MAX_VALUE);

        medBox.setItems(medicines);
        medBox.setMaxWidth(Double.MAX_VALUE);
        medBox.setPromptText("Select medicine");
        medBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Medicine m) {
                return m == null ? "" : m.getCode() + " - " + m.getName() + " (Stock: " + m.getStock() + ")";
            }

            @Override
            public Medicine fromString(String s) {
                return null;
            }
        });

        Runnable updateTotalPrice = () -> {
            Medicine m = medBox.getValue();
            if (m == null) return;
            try {
                int q = Integer.parseInt(qtyField.getText().trim());
                if (q > 0) {
                    priceField.setText(String.valueOf(q * m.getUnitPrice()));
                }
            } catch (NumberFormatException ignored) {
            }
        };
        medBox.setOnAction(e -> updateTotalPrice.run());
        qtyField.textProperty().addListener((obs, o, n) -> updateTotalPrice.run());

        Button recordBtn = new Button("Record Sale");
        recordBtn.getStyleClass().add("btn-primary");
        recordBtn.setMaxWidth(Double.MAX_VALUE);
        recordBtn.setOnAction(e -> handleCreate());

        Button deleteBtn = new Button("Delete Selected");
        deleteBtn.getStyleClass().add("btn-danger");
        deleteBtn.setMaxWidth(Double.MAX_VALUE);
        deleteBtn.setOnAction(e -> handleDelete());

        VBox form = new VBox(8,
                title,
                UiHelper.fieldLabel("Sale ID"), saleIdField,
                UiHelper.fieldLabel("Medicine"), medBox,
                UiHelper.fieldLabel("Quantity"), qtyField,
                UiHelper.fieldLabel("Total Price"), priceField,
                UiHelper.fieldLabel("Date"), datePicker,
                recordBtn,
                deleteBtn
        );
        form.getStyleClass().add("card-pane");
        form.setPrefWidth(270);
        return form;
    }

    private void handleCreate() {
        Medicine med = medBox.getValue();
        if (med == null) {
            UiHelper.showError("No Medicine", "Please select a medicine.");
            return;
        }
        try {
            String saleId = saleIdField.getText().trim();
            boolean exists = sales.stream().anyMatch(s -> s.getSaleId().equalsIgnoreCase(saleId));
            if (exists) {
                UiHelper.showError("Duplicate Sale ID", "Sale ID '" + saleId + "' already exists.");
                return;
            }
            int qty = Integer.parseInt(qtyField.getText().trim());
            double price = Double.parseDouble(priceField.getText().trim());
            LocalDate date = datePicker.getValue();

            if (qty > med.getStock()) {
                throw new InsufficientStockException(
                        "Only " + med.getStock() + " units of " + med.getName() + " available.");
            }

            Sale sale = new Sale(saleId, med.getCode(), qty, price, date);
            med.setStock(med.getStock() - qty);
            sales.add(sale);

            saleRepo.save(sales);
            medRepo.save(medicines);
            onDataChanged.run();

            saleIdField.clear();
            qtyField.clear();
            priceField.clear();
            medBox.setValue(null);
        } catch (InsufficientStockException ex) {
            UiHelper.showError("Insufficient Stock", ex.getMessage());
        } catch (NumberFormatException ex) {
            UiHelper.showError("Invalid Number", "Quantity and Price must be valid numbers.");
        } catch (IllegalArgumentException ex) {
            UiHelper.showError("Validation Error", ex.getMessage());
        } catch (IOException ex) {
            UiHelper.showError("Save Failed", "Could not save CSV files: " + ex.getMessage());
        }
    }

    private void handleDelete() {
        Sale selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiHelper.showError("No Selection", "Select a sale from the table to delete.");
            return;
        }
        if (UiHelper.confirm("Delete Sale", "Delete sale " + selected.getSaleId() + "?")) {
            sales.remove(selected);
            try {
                saleRepo.save(sales);
                onDataChanged.run();
            } catch (IOException ex) {
                UiHelper.showError("Save Failed", "Could not write sales.csv: " + ex.getMessage());
            }
        }
    }

    private void reloadFromCsv() {
        try {
            sales.setAll(saleRepo.load());
            onDataChanged.run();
            UiHelper.showInfo("Reloaded", "Loaded " + sales.size() + " sales (skipped " + saleRepo.getSkippedCount() + " bad rows).");
        } catch (IOException ex) {
            UiHelper.showError("Load Failed", "Could not read sales.csv: " + ex.getMessage());
        }
    }
}
