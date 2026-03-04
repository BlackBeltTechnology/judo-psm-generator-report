# report-jasper-report Specification

## Purpose

Contains Handlebars templates that generate JasperReports XML template files (`.jrxml`), data adapter configurations (`.jrdax`), and localization properties for each qualifying `TransferObjectType` in the PSM model.

## Architecture

Templates are in `src/main/resources/jasper/`:
- `master-report.jrxml.hbs` — Main report template per type
- `sub-report.jrxml.hbs` — Sub-report template for collection relations
- `data-adapter.jrdax.hbs` — JasperReports data adapter config
- `localization.properties.hbs` — Localization properties (generated only when `locales` parameter is set)

Generated `.jrxml` files are compiled to `.jasper` binary format by the `jasperreports-plugin` during the Maven build.

## Requirements

### Requirement: Master report JRXML generation

`master-report.jrxml.hbs` SHALL generate a valid JasperReports `.jrxml` file for each qualifying `TransferObjectType`, declaring fields for all `TransferAttribute` instances and parameters for sub-report references.

#### Scenario: Attribute fields
- **GIVEN** a `TransferObjectType` with attributes `orderDate` (DateType) and `totalAmount` (NumericType)
- **WHEN** the template is applied
- **THEN** the generated `.jrxml` contains `<field>` elements for `orderDate` and `totalAmount` with correct Java type classes

#### Scenario: Report styles
- **GIVEN** any generated master report
- **WHEN** the `.jrxml` is inspected
- **THEN** it contains predefined styles `Table_TH` (header), `Table_CH` (column header), and `Table_TD` (table data)

### Requirement: Sub-report JRXML generation

`sub-report.jrxml.hbs` SHALL generate a sub-report `.jrxml` for each collection `TransferObjectRelation` on a `TransferObjectType`.

#### Scenario: Collection relation sub-report
- **GIVEN** a `TransferObjectType` `OrderInfo` with a collection relation `items` of type `OrderItem`
- **WHEN** the template is applied
- **THEN** it generates a sub-report `.jrxml` with fields matching `OrderItem` attributes

#### Scenario: Sub-report reference in master
- **GIVEN** a master report with a collection relation
- **WHEN** both master and sub-report templates are applied
- **THEN** the master report's `.jrxml` contains a `<subreport>` element referencing the sub-report's compiled `.jasper` path

### Requirement: Data adapter generation

`data-adapter.jrdax.hbs` SHALL generate a `.jrdax` file pointing to the generated `{Type}DataSourceProvider` class for JasperReports Studio integration.

#### Scenario: Data adapter config
- **GIVEN** a `TransferObjectType` named `OrderInfo`
- **WHEN** the template is applied
- **THEN** the generated `.jrdax` references `OrderInfoDataSourceProvider` as the data source provider class

### Requirement: Localization properties generation

`localization.properties.hbs` SHALL generate localization property files when the `locales` template parameter is configured.

#### Scenario: Locale-specific property files
- **GIVEN** `locales` = `hu,en`
- **WHEN** the template is applied
- **THEN** property files are generated for each locale with keys for attribute labels and report titles

#### Scenario: No locales configured
- **GIVEN** `locales` is not set
- **WHEN** generation runs
- **THEN** no localization property files are generated
