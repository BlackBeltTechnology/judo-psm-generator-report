# report-test Specification

## Purpose

Integration test module that validates the complete report generation pipeline by running the generator against 23+ PSM test models, compiling the generated `.jrxml` files, and executing the generated report code to produce output in all supported formats.

## Architecture

The test module has no production source code. Its Maven build:
1. Runs `judo-psm-generator-maven-plugin` with 23 separate execution configurations, each targeting a different PSM model from `src/test/resources/model/`
2. Compiles generated `.jrxml` → `.jasper` using `jasperreports-plugin` (4 threads)
3. Adds generated Java sources as test sources via `build-helper-maven-plugin`
4. Runs JUnit 5 test classes that invoke the generated report APIs

Test models include: Northwind, SalesModel (multiple variants), AssociationRelationships, CompositionRelationships, Functions, NavigationTest, Operators, and others.

## Requirements

### Requirement: Full pipeline validation

The test module SHALL execute the complete generation pipeline for each test model, from PSM model input through to compiled `.jasper` output, without errors.

#### Scenario: Successful generation and compilation
- **GIVEN** a PSM test model (e.g., `northwind-psm.model`)
- **WHEN** `./mvnw clean test -pl judo-psm-generator-report-test` is run
- **THEN** the generator produces Java and `.jrxml` files, the JRXML compiler produces `.jasper` files, and the generated Java compiles without errors

### Requirement: Multi-format report output

The test classes SHALL verify that generated reports can produce valid output in all four supported formats: PDF, HTML, CSV, and XLSX.

#### Scenario: PDF report generation
- **GIVEN** a generated `InternationalOrderInfoReport` class and compiled `.jasper` template
- **WHEN** `generateInternationalOrderInfoReport(ReportUtil.OutputType.PDF, dto, file)` is called
- **THEN** a valid PDF file is written to the target directory

#### Scenario: HTML report generation
- **GIVEN** a generated report class and compiled `.jasper` template
- **WHEN** `generateReport` is called with `OutputType.HTML`
- **THEN** a valid HTML file is written

#### Scenario: CSV report generation
- **GIVEN** a generated report class and compiled `.jasper` template
- **WHEN** `generateReport` is called with `OutputType.CSV`
- **THEN** a valid CSV file is written

#### Scenario: XLSX report generation
- **GIVEN** a generated report class and compiled `.jasper` template
- **WHEN** `generateReport` is called with `OutputType.XLSX`
- **THEN** a valid XLSX file is written

### Requirement: Test data factory validation

The tests SHALL use generated `DataFactory` classes to create populated test DTOs, validating that the factory produces usable data.

#### Scenario: Factory-generated test data
- **GIVEN** a generated `InternationalOrderInfoDataFactory`
- **WHEN** `createInternationalOrderInfo()` is called
- **THEN** it returns a populated DTO instance that can be passed to the report generator without null pointer exceptions

### Requirement: Multiple model coverage

The test module SHALL include execution configurations for models covering diverse PSM features: associations, compositions, functions, operators, derived containers, ternary relationships, CRUD actions, and operation parameters.

#### Scenario: Diverse model generation
- **GIVEN** the 23+ PSM models in `src/test/resources/model/`
- **WHEN** the Maven build runs all generator executions
- **THEN** each model generates valid output without errors, covering edge cases in the template logic
