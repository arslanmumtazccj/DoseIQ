package src.GUI;

import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import src.model.Batch;
import src.model.Medicine;
import src.model.Sale;
import src.repository.BatchMapper;
import src.repository.CsvRepository;
import src.repository.MedicineMapper;
import src.repository.SaleMapper;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;

public class TestGUI extends Application {

    private final CsvRepository<Medicine> medRepo =
            new CsvRepository<>(Path.of("data/medicine.csv"), new MedicineMapper());
    private final CsvRepository<Sale> saleRepo =
            new CsvRepository<>(Path.of("data/sales.csv"), new SaleMapper());
    private final CsvRepository<Batch> batchRepo =
            new CsvRepository<>(Path.of("data/batches.csv"), new BatchMapper());

    private final ObservableList<Medicine> medicines = FXCollections.observableArrayList();
    private final ObservableList<Sale> sales = FXCollections.observableArrayList();
    private final ObservableList<Batch> batches = FXCollections.observableArrayList();

    private final TableView<Medicine> medTable = new TableView<>(medicines);
    private final TableView<Sale> saleTable = new TableView<>(sales);
    private final TableView<Batch> batchTable = new TableView<>(batches);

    @Override
    public void start(Stage primaryStage) {
        loadAllData();

        TabPane tabPane = new TabPane(
                createMedicineTab(),
                createSalesTab(),
                createBatchTab()
        );

        VBox root = new VBox(10, tabPane);
        root.setPadding(new Insets(10));

        primaryStage.setTitle("DoseIQ");
        primaryStage.setScene(new Scene(root, 800, 550));
        primaryStage.show();
    }

    private void loadAllData() {
        try {
            medicines.setAll(medRepo.load());
            sales.setAll(saleRepo.load());
            batches.setAll(batchRepo.load());
        } catch (IOException ex) {
            showError("Could not load CSV files: " + ex.getMessage());
        }
    }

    // ---------------- MEDICINES TAB ----------------
    private Tab createMedicineTab() {
        Tab tab = new Tab("Medicines");
        tab.setClosable(false);

        TableColumn<Medicine, String> codeCol = new TableColumn<>("Code");
        codeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCode()));
        TableColumn<Medicine, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        TableColumn<Medicine, Number> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getUnitPrice()));
        TableColumn<Medicine, Number> levelCol = new TableColumn<>("Reorder Level");
        levelCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getLevel()));
        TableColumn<Medicine, Number> stockCol = new TableColumn<>("Stock");
        stockCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStock()));
        medTable.getColumns().addAll(codeCol, nameCol, priceCol, levelCol, stockCol);
        medTable.setPrefHeight(250);

        TextField codeField = new TextField();
        TextField nameField = new TextField();
        TextField priceField = new TextField();
        TextField levelField = new TextField();
        TextField stockField = new TextField();

        medTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, m) -> {
            if (m != null) {
                codeField.setText(m.getCode());
                nameField.setText(m.getName());
                priceField.setText(String.valueOf(m.getUnitPrice()));
                levelField.setText(String.valueOf(m.getLevel()));
                stockField.setText(String.valueOf(m.getStock()));
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.add(new Label("Code:"), 0, 0);
        grid.add(codeField, 1, 0);
        grid.add(new Label("Name:"), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("Price:"), 0, 2);
        grid.add(priceField, 1, 2);
        grid.add(new Label("Reorder Level:"), 0, 3);
        grid.add(levelField, 1, 3);
        grid.add(new Label("Stock:"), 0, 4);
        grid.add(stockField, 1, 4);

        Button addBtn = new Button("Add");
        Button updateBtn = new Button("Update");
        Button deleteBtn = new Button("Delete");
        Button reloadBtn = new Button("Reload CSV");

        addBtn.setOnAction(e -> {
            try {
                Medicine m = new Medicine(
                        codeField.getText(),
                        nameField.getText(),
                        Double.parseDouble(priceField.getText().trim()),
                        Integer.parseInt(levelField.getText().trim()),
                        Integer.parseInt(stockField.getText().trim())
                );
                medicines.add(m);
                medRepo.save(medicines);
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        updateBtn.setOnAction(e -> {
            Medicine selected = medTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Select a medicine first.");
                return;
            }
            try {
                selected.setName(nameField.getText());
                selected.setUnitPrice(Double.parseDouble(priceField.getText().trim()));
                selected.setLevel(Integer.parseInt(levelField.getText().trim()));
                selected.setStock(Integer.parseInt(stockField.getText().trim()));
                medTable.refresh();
                medRepo.save(medicines);
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        deleteBtn.setOnAction(e -> {
            Medicine selected = medTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Select a medicine first.");
                return;
            }
            try {
                medicines.remove(selected);
                medRepo.save(medicines);
            } catch (IOException ex) {
                showError(ex.getMessage());
            }
        });

        reloadBtn.setOnAction(e -> loadAllData());

        HBox buttons = new HBox(10, addBtn, updateBtn, deleteBtn, reloadBtn);
        VBox layout = new VBox(10, medTable, grid, buttons);
        layout.setPadding(new Insets(10));
        tab.setContent(layout);
        return tab;
    }

    // ---------------- SALES TAB ----------------
    private Tab createSalesTab() {
        Tab tab = new Tab("Sales");
        tab.setClosable(false);

        TableColumn<Sale, String> idCol = new TableColumn<>("Sale ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSaleId()));
        TableColumn<Sale, String> medCol = new TableColumn<>("Medicine Code");
        medCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMedicineCode()));
        TableColumn<Sale, Number> qtyCol = new TableColumn<>("Quantity");
        qtyCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantity()));
        TableColumn<Sale, Number> priceCol = new TableColumn<>("Price");
        priceCol.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getPrice()));
        TableColumn<Sale, LocalDate> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getDate()));
        saleTable.getColumns().addAll(idCol, medCol, qtyCol, priceCol, dateCol);
        saleTable.setPrefHeight(250);

        TextField idField = new TextField();
        TextField medCodeField = new TextField();
        TextField qtyField = new TextField();
        TextField priceField = new TextField();
        TextField dateField = new TextField(LocalDate.now().toString());

        saleTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, s) -> {
            if (s != null) {
                idField.setText(s.getSaleId());
                medCodeField.setText(s.getMedicineCode());
                qtyField.setText(String.valueOf(s.getQuantity()));
                priceField.setText(String.valueOf(s.getPrice()));
                dateField.setText(s.getDate().toString());
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.add(new Label("Sale ID:"), 0, 0);
        grid.add(idField, 1, 0);
        grid.add(new Label("Medicine Code:"), 0, 1);
        grid.add(medCodeField, 1, 1);
        grid.add(new Label("Quantity:"), 0, 2);
        grid.add(qtyField, 1, 2);
        grid.add(new Label("Price:"), 0, 3);
        grid.add(priceField, 1, 3);
        grid.add(new Label("Date (YYYY-MM-DD):"), 0, 4);
        grid.add(dateField, 1, 4);

        Button addBtn = new Button("Record Sale");
        Button deleteBtn = new Button("Delete");
        Button reloadBtn = new Button("Reload CSV");

        addBtn.setOnAction(e -> {
            try {
                int qty = Integer.parseInt(qtyField.getText().trim());
                String medCode = medCodeField.getText().trim();

                Medicine med = medRepo.findByCode(medCode).orElse(null);
                if (med == null) {
                    showError("Medicine not found: " + medCode);
                    return;
                }
                if (qty > med.getStock()) {
                    showError("Not enough stock! Available: " + med.getStock());
                    return;
                }

                Sale sale = new Sale(
                        idField.getText(),
                        medCode,
                        qty,
                        Double.parseDouble(priceField.getText().trim()),
                        LocalDate.parse(dateField.getText().trim())
                );
                med.setStock(med.getStock() - qty);
                sales.add(sale);
                saleRepo.save(sales);
                medRepo.save(medicines);
                medTable.refresh();
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        deleteBtn.setOnAction(e -> {
            Sale selected = saleTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Select a sale first.");
                return;
            }
            try {
                sales.remove(selected);
                saleRepo.save(sales);
            } catch (IOException ex) {
                showError(ex.getMessage());
            }
        });

        reloadBtn.setOnAction(e -> loadAllData());

        HBox buttons = new HBox(10, addBtn, deleteBtn, reloadBtn);
        VBox layout = new VBox(10, saleTable, grid, buttons);
        layout.setPadding(new Insets(10));
        tab.setContent(layout);
        return tab;
    }

    // ---------------- BATCHES TAB ----------------
    private Tab createBatchTab() {
        Tab tab = new Tab("Batches");
        tab.setClosable(false);

        TableColumn<Batch, String> idCol = new TableColumn<>("Batch ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBatchId()));
        TableColumn<Batch, String> medCol = new TableColumn<>("Medicine Code");
        medCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getMedicineCode()));
        TableColumn<Batch, Number> qtyCol = new TableColumn<>("Quantity");
        qtyCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getQuantity()));
        TableColumn<Batch, LocalDate> expCol = new TableColumn<>("Expiry");
        expCol.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue().getExpiry()));
        batchTable.getColumns().addAll(idCol, medCol, qtyCol, expCol);
        batchTable.setPrefHeight(250);

        TextField idField = new TextField();
        TextField medCodeField = new TextField();
        TextField qtyField = new TextField();
        TextField expField = new TextField("2027-01-01");

        batchTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, b) -> {
            if (b != null) {
                idField.setText(b.getBatchId());
                medCodeField.setText(b.getMedicineCode());
                qtyField.setText(String.valueOf(b.getQuantity()));
                expField.setText(b.getExpiry().toString());
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.add(new Label("Batch ID:"), 0, 0);
        grid.add(idField, 1, 0);
        grid.add(new Label("Medicine Code:"), 0, 1);
        grid.add(medCodeField, 1, 1);
        grid.add(new Label("Quantity:"), 0, 2);
        grid.add(qtyField, 1, 2);
        grid.add(new Label("Expiry (YYYY-MM-DD):"), 0, 3);
        grid.add(expField, 1, 3);

        Button addBtn = new Button("Add");
        Button updateBtn = new Button("Update");
        Button deleteBtn = new Button("Delete");
        Button reloadBtn = new Button("Reload CSV");

        addBtn.setOnAction(e -> {
            try {
                Batch b = new Batch(
                        idField.getText(),
                        medCodeField.getText(),
                        Integer.parseInt(qtyField.getText().trim()),
                        LocalDate.parse(expField.getText().trim())
                );
                batches.add(b);
                batchRepo.save(batches);
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        updateBtn.setOnAction(e -> {
            Batch selected = batchTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Select a batch first.");
                return;
            }
            try {
                selected.setQuantity(Integer.parseInt(qtyField.getText().trim()));
                selected.setExpiry(LocalDate.parse(expField.getText().trim()));
                batchTable.refresh();
                batchRepo.save(batches);
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        deleteBtn.setOnAction(e -> {
            Batch selected = batchTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showError("Select a batch first.");
                return;
            }
            try {
                batches.remove(selected);
                batchRepo.save(batches);
            } catch (IOException ex) {
                showError(ex.getMessage());
            }
        });

        reloadBtn.setOnAction(e -> loadAllData());

        HBox buttons = new HBox(10, addBtn, updateBtn, deleteBtn, reloadBtn);
        VBox layout = new VBox(10, batchTable, grid, buttons);
        layout.setPadding(new Insets(10));
        tab.setContent(layout);
        return tab;
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
