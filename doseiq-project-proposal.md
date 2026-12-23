# DoseIQ — Project Proposal

**Course:** Object Oriented Programming (Java)
**Team:** Arslan Mumtaz, Manahil Tariq

## Abstract

DoseIQ is a desktop pharmacy inventory, sales, and batch management application built in Java with a JavaFX GUI. It replaces manual notebooks and plain spreadsheets with a structured, object-oriented system that validates records, manages stock and batch expiry dates, deducts inventory automatically when sales are recorded, and persists all data to CSV files.

## Problem Statement

Small pharmacies often track medicines, batches, and daily sales in notebooks or unvalidated spreadsheets. This leads to human errors—such as negative stock, missing fields, or overselling out-of-stock items—and makes it hard to keep inventory accurate across sales. DoseIQ solves this by enforcing validation at the object level and keeping CSV storage in sync with every action.

## Core Features

- **Medicines Management (CRUD)** — View all medicines in a JavaFX `TableView`; add new medicines, update price/reorder level/stock, delete records, and reload from `data/medicine.csv`.
- **Sales Recording (CRUD)** — Record new sales with quantity, price, and date; validates stock availability, deducts the sold quantity from the matching medicine, and saves both `data/sales.csv` and `data/medicine.csv`.
- **Batch Tracking (CRUD)** — Track medicine batches with batch IDs, quantities, and expiry dates (`LocalDate`), with full add, update, delete, and reload support in `data/batches.csv`.
- **Error Handling & Popups** — Invalid inputs, missing selections, and insufficient stock are caught and displayed cleanly using JavaFX `Alert` dialogs without crashing the application.

## Data Handling

The application loads and saves its data using CSV files (`data/medicine.csv`, `data/sales.csv`, and `data/batches.csv`). The sample dataset intentionally includes malformed rows (such as blank names, negative quantities, or invalid dates). `CsvRepository<T>` catches validation and parsing errors per row, skips and logs the bad lines, counts them, and loads all valid records cleanly.

## OOP Concepts Demonstrated

| Concept | Where it appears |
|---|---|
| Encapsulation | `Medicine`, `Sale`, and `Batch` with `private` fields and validated constructors/setters |
| Abstraction & Interfaces | `DataRepository<T>` (`load`, `save`, `findByCode`) and `CsvMapper<T>` |
| Polymorphism | `MedicineMapper`, `SaleMapper`, and `BatchMapper` implementing `CsvMapper<T>` |
| Generics | Generic `DataRepository<T>`, `CsvMapper<T>`, and `CsvRepository<T>` reused across all 3 entities |
| Lambda Expressions & Streams | `TableColumn` cell value factories, button event handlers, and `findByCode` stream filtering |
| Exception Handling | Custom `InvalidRecordException` and `InsufficientStockException` alongside constructor validation and JavaFX `Alert` dialogs |
| File Handling | `BufferedReader` / `BufferedWriter` CSV load and save with try-with-resources and corrupt-row recovery |

## Technology

Java (JDK 17+), JavaFX for the desktop GUI (`TabPane`, `TableView`, `GridPane`, `VBox`, `HBox`). No external libraries or database: all persistence is handled through plain Java file I/O and CSV files.

## Project Structure

- `src/model/` — `Medicine.java`, `Sale.java`, `Batch.java`, `Test.java`
- `src/repository/` — `DataRepository.java`, `CsvMapper.java`, `CsvRepository.java`, `MedicineMapper.java`, `SaleMapper.java`, `BatchMapper.java`
- `src/exception/` — `InvalidRecordException.java`, `InsufficientStockException.java`
- `src/GUI/` — `TestGUI.java`
- `data/` — `medicine.csv`, `sales.csv`, `batches.csv`

## Expected Outcome

A clean, layered Java desktop application that demonstrates core object-oriented design principles—encapsulation, interfaces, generics, exception handling, and file I/O—working together in a practical pharmacy management tool.
