# JUDO PSM Report Generator - Project Documentation

## Project Overview


**Repository:** BlackBeltTechnology/judo-psm-generator-report
**License:** Eclipse Public License 2.0 (EPL-2.0)
**Java Version:** 21
**Build System:** Maven 3.9.4 with Maven Wrapper (`./mvnw`)

1. Generates JasperReports-based reporting solutions from JUDO PSM (Platform Specific Model) models
2. Produces Java source files (report facades, data sources, data factories), `.jrxml` report templates, data adapter configs, and localization properties
3. Uses Handlebars templates driven by `@TemplateHelper`-annotated helper classes that navigate the PSM metamodel
4. Supports four output formats at runtime: PDF, HTML, CSV, and XLSX
5. Part of the JUDO platform ecosystem for model-driven application development

## Code Instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer - give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Directory Structure

```
judo-psm-generator-report/
├── judo-psm-generator-report-common/     # Shared helper classes and Handlebars fragments
├── judo-psm-generator-report-jasper-java/ # .hbs templates → Java source generation
├── judo-psm-generator-report-jasper-report/ # .hbs templates → JRXML report generation
├── judo-psm-generator-report-test/       # Integration tests with 20+ PSM models
├── .github/workflows/                    # GitHub Actions CI/CD pipelines
├── .mvn/wrapper/                         # Maven wrapper config
├── pom.xml                               # Parent POM with dependency management
└── logback-test.xml                      # Test logging configuration
```

## Core Modules

### Template Helpers (Shared Logic)

| Module | Type | Purpose |
|--------|------|---------|
| `judo-psm-generator-report-common/` | Java library | 9 helper classes extending `StaticMethodValueResolver`, annotated with `@TemplateHelper`. Provides model navigation, naming conventions, type resolution, and context access for Handlebars templates. Also contains `fragment.header.hbs` shared partial. |

### Code Generation Templates

| Module | Type | Purpose |
|--------|------|---------|
| `judo-psm-generator-report-jasper-java/` | Template bundle | 8 `.hbs` templates in `java/report/` and `java/utils/` that generate Java classes: `{Type}Report`, `{Type}DataSource`, `{Type}DataSourceProvider`, `{Type}DataFactory`, `AbstractDataSource`, `ReportUtil`, `ReportField`, `PrimitiveFactory` |
| `judo-psm-generator-report-jasper-report/` | Template bundle | 4 `.hbs` templates in `jasper/` that generate `master-report.jrxml`, `sub-report.jrxml`, `data-adapter.jrdax`, and `localization.properties` |

### Testing

| Module | Type | Purpose |
|--------|------|---------|
| `judo-psm-generator-report-test/` | Integration test | Runs the full generation pipeline against 23+ PSM models (Northwind, SalesModel, AssociationRelationships, etc.), compiles generated `.jrxml` → `.jasper`, and verifies report output in PDF/HTML/CSV/XLSX formats |

## Technology Stack

### Core Technologies
- **Java 21** — Target language and runtime
- **Handlebars 4.1.2** (`com.github.jknack:handlebars`) — Template engine for code generation
- **JasperReports 6.20.5** (`net.sf.jasperreports:jasperreports`) — Report generation framework
- **OpenPDF 1.3.30** — PDF rendering (replaces iText)
- **Spring Expression Language 5.0.0** — Expression evaluation within templates
- **Google Guava 30.0** — Caching (`LoadingCache`) in helper classes
- **Lombok 1.18.34** — Boilerplate reduction in helper classes

### JUDO Platform Dependencies
- `judo-meta-psm` — PSM metamodel (EMF-based)
- `judo-generator-commons` — Base template helper infrastructure (`StaticMethodValueResolver`, `@TemplateHelper`, `@ContextAccessor`)
- `judo-dao-api` — Data Access Object API
- `judo-sdk-common` — SDK common utilities
- `judo-dispatcher-api` — Dispatcher API

### Build & Quality
- **Maven 3.9.4** with `flatten-maven-plugin` for CI-friendly `${revision}` versioning
- **JUnit Jupiter 5.6.2** — Test framework
- **JaCoCo 0.8.12** — Code coverage
- **SonarQube** (`sonar-maven-plugin`) — Code quality analysis
- **maven-bundle-plugin 5.1.2** — OSGi bundle generation
- **jasperreports-plugin 3.5.1** — Compiles `.jrxml` → `.jasper` at build time

## Build Commands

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

# Build with code coverage
./mvnw clean test jacoco:report
```

### Maven Profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Default profile — includes all four modules (active unless `-DskipModules=true`) |
| `sign-artifacts` | Signs artifacts with GPG via `sign-maven-plugin` |
| `release-dummy` | Deploys to a local `/tmp/` directory for testing |
| `release-judong` | Deploys to JudoNG Nexus repository (`nexus.judo.technology`) |
| `release-central` | Deploys to Maven Central via Sonatype OSSRH |
| `generate-github-asciidoc-diagrams` | Generates PNG diagrams from AsciiDoc using PlantUML |
| `update-source-code-license` | Updates EPL-2.0 license headers in source files |

## Key Configuration Files

| File | Purpose |
|------|---------|
| `pom.xml` | Parent POM — dependency versions, plugin management, profiles |
| `logback-test.xml` | SLF4J/Logback configuration for test output |
| `.mvn/wrapper/maven-wrapper.properties` | Maven wrapper version pinning |
| `.github/workflows/build.yml` | Main CI build pipeline (develop branch) |
| `.github/workflows/release.yml` | Manual release workflow |
| `.github/workflows/merge-pr-tagged.yml` | Automated PR merging based on version tags |
| `.github/workflows/bump-version.yml` | Version bumping workflow |
| `.github/dependabot.yml` | Dependabot dependency update configuration |

## Development Environment

**Required:**
- Java 21 JDK
- Maven 3.9.4+ (or use the included `./mvnw` wrapper)

**IDE Setup:**
- `.vscode/settings.json` and `.zed/settings.json` are provided with Java format disabled, auto-build disabled, and Maven source download enabled
- The `.gitignore` excludes `.vscode` — IDE settings are local

## Git Workflow

- **Main Branch:** `develop`
- **Release Branch:** `master` (latest stable release)
- **Versioning:** CI-friendly `${revision}` — development builds use `major.minor.qualifier.date_commitId_branchName` format; release builds use clean `major.minor.qualifier`
- **Branch naming:** `feature/JNG-xxx_summary`, `bugfix/JNG-xxx_summary`, `hotfix/JNG-xxx_summary`
- **Rule:** Every commit must include a JIRA ticket number (`JNG-xxx`)
- **Forking model:** Contributors fork the repo and submit PRs

## Important Notes

1. Helper classes in `report-common` use `@TemplateHelper` annotation and extend `StaticMethodValueResolver` — this is the convention for all Handlebars helpers in the JUDO generator ecosystem
2. `StoredVariableHelper` is the only `@ContextAccessor` class — it uses `ThreadLocal` to expose template parameters (`apiPrefix`, `reportPrefix`, `reportFqNameFilter`, `locales`) to all helper methods
3. The generator filters `TransferObjectType` instances from the PSM model, excluding actor types, query customizers, metadata types, and access points — see `ModelHelper.allReportTransferObjectType()` and `ObjectTypeHelper` for the filtering logic
4. Several helpers use Guava `LoadingCache` for performance (particularly `JavaNamespaceHelper` and `ObjectTypeHelper`) — be aware of caching when debugging naming issues
5. The test module declares 23 separate Maven plugin executions, each targeting a different PSM test model — add new test models by creating a new execution in `judo-psm-generator-report-test/pom.xml`
6. Generated `.jrxml` files must be compiled to `.jasper` by the `jasperreports-plugin` before they can be used at runtime — this happens automatically during the Maven build
7. UUID generation for report elements uses Type 5 (SHA-1 based) UUIDs via `UUIDType5` to produce deterministic, reproducible identifiers

## Related Documentation

- [README.md](README.md) — Usage example and architecture overview
- [CONTRIBUTING.md](CONTRIBUTING.md) — How to contribute, build, and submit PRs
- [.github/CIFLOW.md](.github/CIFLOW.md) — CI/CD pipeline and branching strategy details
- [judo-psm-archetype](https://github.com/BlackBeltTechnology/judo-psm-archetype) — Parent archetype documentation
- [judo-community CONTRIBUTING](https://github.com/BlackBeltTechnology/judo-community/blob/develop/CONTRIBUTING.adoc) — Community contribution guidelines
