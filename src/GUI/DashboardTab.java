package src.GUI;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import src.model.Medicine;
import src.model.Sale;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DashboardTab extends Tab {
    private final ObservableList<Medicine> medicines;
    private final ObservableList<Sale> sales;

    private final BarChart<String, Number> salesBarChart;
    private final PieChart stockPieChart = new PieChart();
    private final ListView<String> lowStockList = new ListView<>();

    public DashboardTab(ObservableList<Medicine> medicines, ObservableList<Sale> sales) {
        super("Dashboard");
        this.medicines = medicines;
        this.sales = sales;
        setClosable(false);

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Medicine Code");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Units Sold");
        this.salesBarChart = new BarChart<>(xAxis, yAxis);
        this.salesBarChart.setLegendVisible(false);
        this.salesBarChart.setAnimated(false);
        this.salesBarChart.setTitle("Units Sold by Medicine");

        this.stockPieChart.setTitle("Stock Value Share");
        this.stockPieChart.setAnimated(false);

        setContent(buildLayout());
        refresh();
    }

    private VBox buildLayout() {
        Label heading = new Label("Analytics & Reports");
        heading.getStyleClass().add("section-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button exportBtn = new Button("Export Summary Report");
        exportBtn.getStyleClass().add("btn-primary");
        exportBtn.setOnAction(e -> exportReport());

        HBox topBar = new HBox(10, heading, spacer, exportBtn);
        topBar.setAlignment(Pos.CENTER_LEFT);

        VBox barCard = new VBox(salesBarChart);
        barCard.getStyleClass().add("card-pane");
        HBox.setHgrow(barCard, Priority.ALWAYS);

        VBox pieCard = new VBox(stockPieChart);
        pieCard.getStyleClass().add("card-pane");
        HBox.setHgrow(pieCard, Priority.ALWAYS);

        HBox chartsRow = new HBox(14, barCard, pieCard);
        VBox.setVgrow(chartsRow, Priority.ALWAYS);

        Label alertTitle = new Label("Low Stock Alerts (Stock <= Reorder Level)");
        alertTitle.getStyleClass().add("section-title");
        lowStockList.setPrefHeight(120);
        VBox alertCard = new VBox(8, alertTitle, lowStockList);
        alertCard.getStyleClass().add("card-pane");

        VBox root = new VBox(14, topBar, chartsRow, alertCard);
        root.setPadding(new Insets(14));
        return root;
    }

    public void refresh() {
        Map<String, Integer> unitsByMed = sales.stream()
                .collect(Collectors.groupingBy(
                        Sale::getMedicineCode,
                        Collectors.summingInt(Sale::getQuantity)
                ));

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        unitsByMed.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .forEach(e -> series.getData().add(new XYChart.Data<>(e.getKey(), e.getValue())));
        salesBarChart.getData().setAll(series);

        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        for (Medicine m : medicines) {
            double value = m.getUnitPrice() * m.getStock();
            if (value > 0) {
                pieData.add(new PieChart.Data(m.getName(), value));
            }
        }
        stockPieChart.setData(pieData);

        List<String> alerts = medicines.stream()
                .filter(m -> m.getStock() <= m.getLevel())
                .map(m -> m.getCode() + " — " + m.getName()
                        + " (Stock: " + m.getStock() + ", Reorder Level: " + m.getLevel() + ")")
                .toList();
        lowStockList.getItems().setAll(
                alerts.isEmpty() ? List.of("All medicines are above reorder level.") : alerts
        );
    }

    private void exportReport() {
        Path reportPath = Path.of("data/report.txt");
        double totalRevenue = sales.stream().mapToDouble(Sale::getPrice).sum();
        int totalUnits = sales.stream().mapToInt(Sale::getQuantity).sum();
        double totalStockValue = medicines.stream()
                .mapToDouble(m -> m.getUnitPrice() * m.getStock())
                .sum();

        try (BufferedWriter writer = Files.newBufferedWriter(reportPath)) {
            writer.write("DoseIQ — Pharmacy Summary Report (" + LocalDate.now() + ")");
            writer.newLine();
            writer.write("================================================");
            writer.newLine();
            writer.write(String.format("Total Medicines: %d%n", medicines.size()));
            writer.write(String.format("Total Stock Value: Rs. %.2f%n", totalStockValue));
            writer.write(String.format("Total Units Sold: %d%n", totalUnits));
            writer.write(String.format("Total Revenue: Rs. %.2f%n", totalRevenue));
            writer.newLine();
            writer.write("Low Stock Alerts:");
            writer.newLine();
            for (String item : lowStockList.getItems()) {
                writer.write(" - " + item);
                writer.newLine();
            }
            UiHelper.showInfo("Report Exported", "Saved summary report to " + reportPath);
        } catch (IOException ex) {
            UiHelper.showError("Export Failed", "Could not write report: " + ex.getMessage());
        }
    }
}
