# DoseIQ — Project Proposal

**Course:** Object Oriented Programming (Java)
**Team:** Arslan Mumtaz, Manahil Tariq
**Duration:** 6 days

## Abstract

DoseIQ is a desktop pharmacy management and analytics application built in Java with a JavaFX GUI. It goes beyond a typical CRUD inventory system: on top of sales and stock management, it includes an analytics engine that computes business insights (revenue trends, expiry risk, low-stock alerts) and a forecasting model, implemented from first principles, that predicts upcoming demand for each medicine from the shop's own historical data.

## Problem Statement

Small pharmacies track stock and sales in notebooks or plain spreadsheets. This gives them storage but no insight: they cannot see which medicines are losing money by expiring on the shelf, which are about to run out, or how much of each medicine to reorder for next week. DoseIQ turns a pharmacy's raw records into decisions.

## Core Features

- **Dashboard** — KPI cards (revenue, units sold, stock value) with bar, pie, and line charts (JavaFX built-in charts).
- **Inventory management** — searchable table of medicines; recording a sale validates stock, deducts it, and appends to the sales file.
- **Expiry risk report** — batches grouped by 30/60/90-day windows with the rupee value at risk.
- **Stock alerts** — per-medicine reorder levels with visual warnings.
- **Demand forecast** — a linear regression model (ordinary least squares, written from scratch, no libraries) fitted on daily sales history to predict next week's demand per medicine.
- **Report export** — a plain-text/CSV monthly summary of revenue, top sellers, expiry risk, and alerts.

## Data Handling

The application loads and saves its data as CSV files (medicines, sales, batches). The dataset intentionally includes malformed records (missing fields, negative quantities, invalid dates). The loader detects these, throws custom exceptions, skips and logs the bad rows, and reports the count to the user — demonstrating realistic data cleaning alongside file I/O and exception handling.

## OOP Concepts Demonstrated

| Concept | Where it appears |
|---|---|
| Encapsulation | `Medicine`, `Sale`, `Batch` with validated constructors |
| Abstraction & interfaces | `DataRepository` interface (`load`, `save`, `findByCode`) |
| Polymorphism | `CsvRepository` vs `InMemoryRepository` behind one interface |
| Generics | typed `Repository<T>` used by all entities |
| Inheritance & composition | exception hierarchy; `AnalyticsEngine` composed of services |
| Lambda expressions & streams | aggregation, filtering, and top-N queries in `AnalyticsEngine` |
| Exception handling | custom `InvalidRecordException`, `InsufficientStockException` with GUI error dialogs |
| File handling | CSV load/save with corrupt-row recovery |

## Technology

Java (JDK 17+), JavaFX for the GUI and charts. No external libraries or database: every analytic, including the regression model, is implemented in plain Java.

## Timeline (6 Days)

| Day | Milestone |
|---|---|
| 1 | Class design, CSV schemas, custom exceptions; domain classes + file loading |
| 2 | Repository layer (streams/lambdas); analytics engine (stats, expiry, alerts) |
| 3 | Forecasting model from scratch + validation on sample data |
| 4 | JavaFX dashboard: table, charts, sale recording |
| 5 | Polish: error dialogs, report export, demo dataset generator |
| 6 | Buffer, integration testing, presentation preparation |

## Expected Outcome

A fully functional, professionally layered desktop application that turns raw pharmacy records into actionable insight — and a demonstration that strong object-oriented design and applied data analysis reinforce each other.