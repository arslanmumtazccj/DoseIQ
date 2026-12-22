package src.GUI;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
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
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;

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

    private final Label totalMedsLbl = new Label("0");
    private final Label stockValueLbl = new Label("Rs. 0.00");
    private final Label lowStockLbl = new Label("0");
    private final Label revenueLbl = new Label("Rs. 0.00");
    private final Label skippedLbl = new Label("");

    @Override
    public void start(Stage primaryStage) {
        loadInitialData();

        VBox header = buildHeader();
        HBox kpiBar = buildKpiBar();
        VBox topSection = new VBox(header, kpiBar);

        DashboardTab dashboardTab = new DashboardTab(medicines, sales);
        MedicineTab[] medTabRef = new MedicineTab[1];
        Runnable onDataChanged = () -> {
            updateKpis();
            dashboardTab.refresh();
            if (medTabRef[0] != null) {
                medTabRef[0].refreshTable();
            }
        };

        MedicineTab medicineTab = new MedicineTab(medRepo, medicines, onDataChanged);
        medTabRef[0] = medicineTab;
        SalesTab salesTab = new SalesTab(saleRepo, medRepo, sales, medicines, onDataChanged);
        BatchesTab batchesTab = new BatchesTab(batchRepo, batches, onDataChanged);

        TabPane tabs = new TabPane(dashboardTab, medicineTab, salesTab, batchesTab);
        BorderPane root = new BorderPane();
        root.setTop(topSection);
        root.setCenter(tabs);

        updateKpis();

        Scene scene = new Scene(root, 1020, 650);
        applyStylesheet(scene);

        primaryStage.setTitle("DoseIQ — Pharmacy Inventory & Sales");
        primaryStage.setMinWidth(860);
        primaryStage.setMinHeight(540);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void loadInitialData() {
        try {
            medicines.setAll(medRepo.load());
        } catch (IOException ex) {
            UiHelper.showError("Load Error", "Failed to load data/medicine.csv: " + ex.getMessage());
        }
        try {
            sales.setAll(saleRepo.load());
        } catch (IOException ex) {
            UiHelper.showError("Load Error", "Failed to load data/sales.csv: " + ex.getMessage());
        }
        try {
            batches.setAll(batchRepo.load());
        } catch (IOException ex) {
            UiHelper.showError("Load Error", "Failed to load data/batches.csv: " + ex.getMessage());
        }
    }

    private VBox buildHeader() {
        Label title = new Label("DoseIQ");
        title.getStyleClass().add("header-title");
        Label subtitle = new Label("Pharmacy Inventory, Sales & Batch Management");
        subtitle.getStyleClass().add("header-subtitle");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        skippedLbl.getStyleClass().add("header-subtitle");

        HBox row = new HBox(12, new VBox(2, title, subtitle), spacer, skippedLbl);
        row.getStyleClass().add("header-bar");
        return new VBox(row);
    }

    private HBox buildKpiBar() {
        HBox bar = new HBox(
                14,
                UiHelper.createKpiCard("Medicines", totalMedsLbl, false),
                UiHelper.createKpiCard("Stock Value", stockValueLbl, false),
                UiHelper.createKpiCard("Low Stock Alerts", lowStockLbl, true),
                UiHelper.createKpiCard("Total Revenue", revenueLbl, false)
        );
        bar.getStyleClass().add("kpi-bar");
        return bar;
    }

    private void updateKpis() {
        totalMedsLbl.setText(String.valueOf(medicines.size()));

        double stockVal = medicines.stream()
                .mapToDouble(m -> m.getUnitPrice() * m.getStock())
                .sum();
        stockValueLbl.setText(String.format("Rs. %.2f", stockVal));

        long lowStockCount = medicines.stream()
                .filter(m -> m.getStock() <= m.getLevel())
                .count();
        lowStockLbl.setText(String.valueOf(lowStockCount));

        double revenue = sales.stream()
                .mapToDouble(Sale::getPrice)
                .sum();
        revenueLbl.setText(String.format("Rs. %.2f", revenue));

        int totalSkipped = medRepo.getSkippedCount() + saleRepo.getSkippedCount() + batchRepo.getSkippedCount();
        skippedLbl.setText(totalSkipped > 0
                ? "CSV skipped " + totalSkipped + " invalid row(s) on load"
                : "All CSV rows valid");
    }

    private void applyStylesheet(Scene scene) {
        URL cssUrl = getClass().getResource("styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
            return;
        }
        Path fallback = Path.of("src/GUI/styles.css");
        if (Files.exists(fallback)) {
            scene.getStylesheets().add(fallback.toUri().toString());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
