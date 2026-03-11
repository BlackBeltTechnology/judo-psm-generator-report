# JUDO PSM Report Generator

A Handlebars-based code generator that produces JasperReports reporting solutions from JUDO PSM (Platform Specific Model) models. It takes a PSM model as input and generates Java source files, JasperReports XML templates (`.jrxml`), data adapters, and localization properties — everything needed to render reports in PDF, HTML, CSV, and XLSX formats.

## How It Works

The generator is driven by a Maven plugin that loads Handlebars templates from three modules, applies them against a PSM model, and writes the output to `target/classes`. At runtime, the generated Java classes use JasperReports to fill compiled report templates with data and export them in the requested format.

```mermaid
flowchart LR
    PSM["PSM Model (.model)"] --> Plugin["judo-psm-generator-maven-plugin"]
    Plugin --> Common["report-common\n(Helper classes)"]
    Plugin --> JavaTpl["report-jasper-java\n(Java templates)"]
    Plugin --> ReportTpl["report-jasper-report\n(JRXML templates)"]
    Common --> Output
    JavaTpl --> Output["Generated Sources"]
    ReportTpl --> Output
    Output --> Compile["jasperreports-plugin\ncompiles .jrxml → .jasper"]
    Compile --> Runtime["Runtime Report Generation\n(PDF, HTML, CSV, XLSX)"]
```

## Module Structure

This is a multi-module Maven project with four modules, each serving a distinct role in the generation pipeline:

```mermaid
graph TD
    Parent["judo-psm-generator-report\n(parent POM)"]
    Common["report-common\nHelper classes + fragments"]
    Java["report-jasper-java\nJava .hbs templates"]
    Report["report-jasper-report\nJRXML .hbs templates"]
    Test["report-test\nIntegration tests"]

    Parent --> Common
    Parent --> Java
    Parent --> Report
    Parent --> Test

    Test -.->|uses| Common
    Test -.->|uses| Java
    Test -.->|uses| Report
```

| Module | Purpose |
|--------|---------|
| `judo-psm-generator-report-common` | Shared Handlebars helper classes annotated with `@TemplateHelper`, plus the shared `fragment.header.hbs` partial |
| `judo-psm-generator-report-jasper-java` | Handlebars templates that generate Java classes: report facades, data sources, data factories, and utility classes |
| `judo-psm-generator-report-jasper-report` | Handlebars templates that generate `.jrxml` master/sub-report XML, data adapter configs, and localization properties |
| `judo-psm-generator-report-test` | Integration tests that run the full pipeline against 20+ PSM test models and verify report output in all four formats |

## What Gets Generated

For each qualifying `TransferObjectType` in the PSM model, the generator produces:

| Generated Artifact | Template | Description |
|---|---|---|
| `{Type}Report.java` | `report.java.hbs` | Entry point — call `generate{Type}Report(outputType, dto, file)` to render a report |
| `{Type}DataSource.java` | `dataSource.java.hbs` | JasperReports data source that wraps a DTO instance |
| `{Type}DataSourceProvider.java` | `dataSourceProvider.java.hbs` | Provider for JasperReports Studio design-time support |
| `{Type}DataFactory.java` | `dataFactory.java.hbs` | Factory that creates populated test DTOs with random data |
| `{Type}Master.jrxml` | `master-report.jrxml.hbs` | Main JasperReports XML template |
| `{Type}Sub.jrxml` | `sub-report.jrxml.hbs` | Sub-report for collection relations |
| `{Type}DataAdapter.jrdax` | `data-adapter.jrdax.hbs` | JasperReports data adapter config |

Plus one-time utility classes: `AbstractDataSource`, `ReportUtil`, `ReportField`, and `PrimitiveFactory`.

## Usage Example

Add the generator plugin to your Maven project. The plugin loads templates from the three generator modules and applies them to a PSM model:

```xml
<plugin>
    <groupId>hu.blackbelt.judo.meta</groupId>
    <artifactId>judo-psm-generator-maven-plugin</artifactId>
    <configuration>
        <uris>
            <uri>mvn:hu.blackbelt.judo.generator:judo-psm-generator-report-common:${report-version}</uri>
            <uri>mvn:hu.blackbelt.judo.generator:judo-psm-generator-report-jasper-java:${report-version}</uri>
            <uri>mvn:hu.blackbelt.judo.generator:judo-psm-generator-report-jasper-report:${report-version}</uri>
        </uris>
        <type>psm-report</type>
        <contextAccessor>hu.blackbelt.judo.psm.generator.report.jasper.StoredVariableHelper</contextAccessor>
        <scanPackages>
            hu.blackbelt.judo.generator.commons,
            hu.blackbelt.judo.psm.generator.report
        </scanPackages>
        <templateParameters>
            <apiPrefix>com.example.api</apiPrefix>
            <reportPrefix>com.example.report</reportPrefix>
            <!-- Optional: regex to generate reports only for matching types -->
            <!-- <reportFqNameFilter>MyModel::reports::.*</reportFqNameFilter> -->
            <!-- Optional: comma-separated locales for i18n -->
            <!-- <locales>hu,de,en,en_US</locales> -->
        </templateParameters>
    </configuration>
</plugin>
```

The generated code is placed in the `target/classes` directory. In a typical project, this generation step is configured as a Maven profile in the model module.

> **Note:** The `judo-psm-archetype-maven-plugin` documentation provides additional context for project setup: [judo-psm-archetype](https://github.com/BlackBeltTechnology/judo-psm-archetype).

## Template Helper Architecture

The generator's logic lives in helper classes that extend `StaticMethodValueResolver` and are annotated with `@TemplateHelper`. These classes expose static methods that Handlebars templates call to navigate the PSM model, compute names, and make decisions about what to generate.

```mermaid
classDiagram
    class StaticMethodValueResolver {
        <<from judo-generator-commons>>
    }

    class StoredVariableHelper {
        +bindContext(Map) void
        +getApiPrefixLocal() String
        +getReportPrefixLocal() String
        +getReportFqNameFilterLocal() String
        +shouldGenerateLocalizationProperties() boolean
    }

    class ModelHelper {
        +allReportTransferObjectType(Model) List
        +isMatchWithFilter(TransferObjectType) boolean
        +modelReportPackageName(Model) String
    }

    class JavaReportHelper {
        +dtoName(TransferObjectType) String
        +dtoFqName(TransferObjectType) String
        +className(TransferObjectType) String
        +namedElementReportPackageName(NamedElement) String
        +primitiveDataTypeDefinition(Primitive) String
    }

    class JavaNamespaceHelper {
        +safeName(String) String
        +fqName(Namespace, String, boolean) String
        +namedElementPackageName(NamedElement) String
        +namedElementApiPackageName(NamedElement) String
    }

    class ObjectTypeHelper {
        +allReportAttributes(TransferObjectType) List
        +allAttributes(TransferObjectType) List
        +allEmbeddedRelation(TransferObjectType) List
        +isActorType(TransferObjectType) boolean
    }

    class AttributeHelper {
        +isOptionalAttribute(TransferAttribute) boolean
        +isDerivedAttribute(TransferAttribute) boolean
        +isParametrizedAttribute(TransferAttribute) boolean
    }

    class RelationHelper {
        +isCollectionRelation(TransferObjectRelation) boolean
        +isDerivedRelation(TransferObjectRelation) boolean
    }

    StaticMethodValueResolver <|-- StoredVariableHelper
    StaticMethodValueResolver <|-- ModelHelper
    StaticMethodValueResolver <|-- JavaReportHelper
    StaticMethodValueResolver <|-- JavaNamespaceHelper
    StaticMethodValueResolver <|-- ObjectTypeHelper
    StaticMethodValueResolver <|-- AttributeHelper
    StaticMethodValueResolver <|-- RelationHelper

    JavaReportHelper ..> StoredVariableHelper : reads context
    JavaReportHelper ..> JavaNamespaceHelper : naming
    ModelHelper ..> ObjectTypeHelper : type filtering
    ObjectTypeHelper ..> AttributeHelper : attribute checks
    ObjectTypeHelper ..> RelationHelper : relation checks
```

## Runtime Report Generation Flow

Once the code is generated and `.jrxml` files are compiled to `.jasper`, reports are produced at runtime like this:

```mermaid
sequenceDiagram
    participant App as Application Code
    participant Report as {Type}Report
    participant Util as ReportUtil
    participant DS as {Type}DataSource
    participant JR as JasperReports Engine

    App->>Report: generate{Type}Report(PDF, dto, file)
    Report->>DS: new {Type}DataSource(dto)
    Report->>Util: getReport(jasperPath)
    Util-->>Report: JasperReport
    Report->>Util: generateReport(report, dataSource, outputType, file)
    Util->>JR: JasperFillManager.fillReport(report, params, dataSource)
    JR-->>Util: JasperPrint
    Util->>JR: export(outputType, jasperPrint, file)
    JR-->>Util: exported file
    Util-->>App: report file on disk
```

## External Dependencies

The project relies on the following key external frameworks and JUDO platform libraries:

```mermaid
graph LR
    subgraph "JUDO Platform"
        PSM["judo-meta-psm\n(PSM metamodel)"]
        GenCommons["judo-generator-commons\n(Template engine)"]
        DAO["judo-dao-api"]
        SDK["judo-sdk-common"]
        Dispatcher["judo-dispatcher-api"]
    end

    subgraph "Report Stack"
        Jasper["JasperReports 6.20.5"]
        OpenPDF["OpenPDF 1.3.30"]
    end

    subgraph "Build & Tooling"
        HBS["Handlebars 4.1.2"]
        SpEL["Spring Expression Language"]
        Guava["Google Guava"]
        Lombok["Lombok"]
    end

    subgraph "This Project"
        Common["report-common"]
        JavaGen["report-jasper-java"]
        ReportGen["report-jasper-report"]
    end

    Common --> PSM
    Common --> GenCommons
    Common --> HBS
    Common --> Guava
    JavaGen --> Common
    ReportGen --> Common
    Common --> Jasper
    Jasper --> OpenPDF
```

## Build Commands

The project uses Maven 3.9.4+ with the Maven wrapper included (`./mvnw`). Java 21 is required.

```bash
# Full build with tests
./mvnw clean install

# Run tests only
./mvnw clean test

# Build a single module
./mvnw clean install -pl judo-psm-generator-report-common

# Skip tests
./mvnw clean install -DskipTests

# Run a single test class
./mvnw -pl judo-psm-generator-report-test -Dtest=InternationalOrderInfoReportTest test
```

## License

This project is licensed under the [Eclipse Public License 2.0](LICENSE.txt) (EPL-2.0) or the [GNU General Public License v2.0](https://www.gnu.org/licenses/old-licenses/gpl-2.0.html) with Classpath exception.
