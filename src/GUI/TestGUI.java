package src.GUI;

import java.io.IOException;
import java.nio.file.Path;
import javafx.application.Application;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import src.model.Medicine;
import src.repository.CsvRepository;
import src.repository.MedicineMapper;

public class TestGUI extends Application {

    @Override
    public void start(Stage primaryStage) {
        Button next = new Button("Show Details");
        VBox root = new VBox(10, next);
        root.setPadding(new Insets(15));
        Scene scene = new Scene(root, 400, 300);

        next.setOnAction(e -> {
            CsvRepository<Medicine> medRepo =
                new CsvRepository<>(Path.of("data/medicine.csv"), new MedicineMapper());

            ObservableList<Medicine> meds = FXCollections.observableArrayList();
            try {
                meds.addAll(medRepo.load());
            } catch (IOException ex) {
                new Alert(Alert.AlertType.ERROR, "Could not read file: " + ex.getMessage()).showAndWait();
                return;
            }

            TableView<Medicine> table = new TableView<>(meds);

            TableColumn<Medicine, String> codeCol = new TableColumn<>("Code");
            codeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCode()));

            TableColumn<Medicine, String> nameCol = new TableColumn<>("Name");
            nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));

            TableColumn<Medicine, Number> priceCol = new TableColumn<>("Price");
            priceCol.setCellValueFactory(d -> new SimpleDoubleProperty(d.getValue().getUnitPrice()));

            TableColumn<Medicine, Number> stockCol = new TableColumn<>("Stock");
            stockCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getStock()));

            table.getColumns().addAll(codeCol, nameCol, priceCol, stockCol);

            Label status = new Label("Loaded " + meds.size() + " medicines (skipped " + medRepo.getSkippedCount() + " bad rows)");
            VBox detailsRoot = new VBox(10, status, table);
            detailsRoot.setPadding(new Insets(15));

            primaryStage.setScene(new Scene(detailsRoot, 700, 450));
        });

        primaryStage.setTitle("DoseIQ");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}