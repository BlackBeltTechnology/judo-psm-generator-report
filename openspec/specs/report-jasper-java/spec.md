# report-jasper-java Specification

## Purpose

Contains Handlebars templates that generate Java source files for JasperReports integration. These templates produce report facade classes, data sources, data factories, and utility classes that enable runtime report generation in PDF, HTML, CSV, and XLSX formats.

## Architecture

Templates are organized in `src/main/resources/` under two directories:
- `java/report/` — Per-type templates: `report.java.hbs`, `dataSource.java.hbs`, `dataSourceProvider.java.hbs`, `dataFactory.java.hbs`
- `java/utils/` — One-time utility templates: `AbstractDataSource.java.hbs`, `ReportUtil.java.hbs`, `ReportField.java.hbs`, `PrimitiveFactory.java.hbs`

Each per-type template is instantiated once per qualifying `TransferObjectType` in the PSM model. Utility templates are generated once per model.

## Requirements

### Requirement: Report facade generation

`report.java.hbs` SHALL generate a `{Type}Report` class with a static method `generate{Type}Report(OutputType, DTO, File)` that orchestrates the full report generation pipeline.

#### Scenario: PDF report generation method
- **GIVEN** a `TransferObjectType` named `OrderInfo`
- **WHEN** the template is applied
- **THEN** it generates `OrderInfoReport.java` with method `generateOrderInfoReport(ReportUtil.OutputType, OrderInfo, File)`

#### Scenario: Report loads compiled jasper template
- **GIVEN** a generated `{Type}Report` class
- **WHEN** `generate{Type}Report` is called
- **THEN** it loads the corresponding `.jasper` file from the classpath and passes it to `ReportUtil.generateReport()`

### Requirement: Data source generation

`dataSource.java.hbs` SHALL generate a `{Type}DataSource` class extending `AbstractDataSource<{Type}>` that wraps a DTO instance for JasperReports consumption.

#### Scenario: Field value access
- **GIVEN** an `OrderInfoDataSource` wrapping an `OrderInfo` DTO
- **WHEN** JasperReports calls `getFieldValue(JRField)` with field name `"orderDate"`
- **THEN** it returns the value of `orderInfo.getOrderDate()`

#### Scenario: Collection relation sub-data-source
- **GIVEN** a `TransferObjectType` with a collection relation `orderItems`
- **WHEN** JasperReports calls `getFieldValue(JRField)` with field name `"orderItems"`
- **THEN** it returns a new `OrderItemDataSource` wrapping the collection

### Requirement: Data source provider generation

`dataSourceProvider.java.hbs` SHALL generate a `{Type}DataSourceProvider` implementing `JRDataSourceProvider` for JasperReports Studio design-time support.

#### Scenario: Field metadata
- **GIVEN** an `OrderInfoDataSourceProvider`
- **WHEN** `getFields(JasperReport)` is called
- **THEN** it returns `JRField[]` with entries for each `TransferAttribute` and `TransferObjectRelation` of the type

### Requirement: Data factory generation

`dataFactory.java.hbs` SHALL generate a `{Type}DataFactory` class with methods to create populated test DTO instances using random primitive values.

#### Scenario: Single instance creation
- **GIVEN** a generated `OrderInfoDataFactory`
- **WHEN** `createOrderInfo()` is called
- **THEN** it returns an `OrderInfo` instance with all attributes populated with random values from `PrimitiveFactory`

#### Scenario: Collection creation
- **GIVEN** a generated `OrderInfoDataFactory`
- **WHEN** `createOrderInfoCollection(5)` is called
- **THEN** it returns a list of 5 populated `OrderInfo` instances

### Requirement: Abstract data source base class

`AbstractDataSource.java.hbs` SHALL generate an `AbstractDataSource<T>` implementing `JRDataSource` that manages iteration over a list of DTOs with `next()` and delegates field access to subclasses.

#### Scenario: Iteration
- **GIVEN** an `AbstractDataSource` with 3 items
- **WHEN** `next()` is called 4 times
- **THEN** it returns `true` 3 times, then `false`

### Requirement: Report utility class

`ReportUtil.java.hbs` SHALL generate a `ReportUtil` class with an `OutputType` enum (PDF, XLSX, CSV, HTML) and methods to fill and export JasperReports.

#### Scenario: Export type selection
- **GIVEN** `OutputType.PDF`
- **WHEN** `ReportUtil.generateReport(report, dataSource, OutputType.PDF, file)` is called
- **THEN** it uses `JRPdfExporter` to write the report

### Requirement: Primitive factory generation

`PrimitiveFactory.java.hbs` SHALL generate a `PrimitiveFactory` class with methods to create random values for all supported PSM primitive types (`word()`, `intValue()`, `longValue()`, `doubleValue()`, `bigDecimalValue()`, `boolValue()`).

#### Scenario: Random string generation
- **WHEN** `PrimitiveFactory.word()` is called
- **THEN** it returns a non-null, non-empty random string
