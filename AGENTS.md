# judo-psm-generator-report — module agent doctrine

## Module purpose

`judo-psm-generator-report` is the estate's *PSM → printable document* template
set: it takes the report-bearing transfer object types of a JUDO PSM model and
emits an entire JasperReports delivery layer around them — the `.jrxml` report
definitions themselves, the `.jrdax` data-adapter descriptors, per-locale
`*Localization.properties` bundles, and the Java glue that feeds a live DTO
instance into Jasper at runtime. Ship no runtime library: the deliverables are
Handlebars `.hbs` templates, `@TemplateHelper`-annotated helper classes whose
`public static` methods templates and SpEL expressions call, and a
`psm-report.yaml` descriptor per module binding each template to a
`factoryExpression` (`#allReportTransferObjectType(#model)`, `#model`,
`#locales`), a `pathExpression`, and — unique to this repo — a
`conditionExpression` (`#isMatchWithFilter(#self)`,
`#shouldGenerateLocalizationProperties()`) that lets a project narrow generation
to selected report types.

The generated Java is a small, closed pipeline. For each report transfer object
type `T` the templates emit `TReport` (static
`generateTReport(ReportUtil.OutputType, T dto, File|OutputStream, Map<String,
Object> params)` entry points that resolve sub-report paths for every embedded
collection relation, default `REPORT_LOCALE`, and hand off to
`ReportUtil.generateReport`), `TDataSource` / `TDataSourceProvider` (adapting
the DTO graph to a `JRDataSource`, sub-reports included), and `TDataFactory`.
Alongside them a per-model utility set — `ReportUtil`, `AbstractDataSource`,
`ReportField`, `PrimitiveFactory` — is generated once per model. The DTOs those
facades accept are the ones `judo-psm-generator-sdk-core` produced, so this repo
sits directly downstream of the SDK generator and the emitted code is compiled
into the same generated application project.

**Repository:** BlackBeltTechnology/judo-psm-generator-report ·
**Artifact:** `hu.blackbelt.judo.generator:judo-psm-generator-report`
(packaging `pom`, version `${revision}`) ·
**License:** EPL-2.0 · **Java:** 21 ·
**Build:** Maven 3.9.4 with the bundled wrapper (`./mvnw`).

## Reactor map

The root `pom.xml` declares its `<modules>` inside the `modules` profile, which
is active unless `-DskipModules=true` is passed. Declared order is build order —
`common` first, since both template bundles depend on its helpers and shared
header partial.

<modules>
  <module>judo-psm-generator-report-common</module>
  <module>judo-psm-generator-report-jasper-java</module>
  <module>judo-psm-generator-report-jasper-report</module>
  <module>judo-psm-generator-report-test</module>
</modules>

| Module | What it contributes |
|---|---|
| `judo-psm-generator-report-common` | Declares an empty `templates:` list — it generates nothing. It is the shared brain of the other two bundles: 9 `@TemplateHelper` classes extending `StaticMethodValueResolver` that walk the PSM graph, decide which transfer object types are reportable, resolve packages/paths/names, map PSM primitives to Jasper field types, and expose template parameters. It also publishes `fragment.header.hbs`, the license banner every generated file opens with. |
| `judo-psm-generator-report-jasper-java` | The Java half of the output. Per model (`factoryExpression: #model`) it emits the `utils/` support set — `ReportUtil` (Jasper fill/export driver and `OutputType` enum), `AbstractDataSource`, `ReportField`, `PrimitiveFactory`. Per report transfer object type it emits `{Type}Report`, `{Type}DataSource`, `{Type}DataSourceProvider`, `{Type}DataFactory`, each gated on `#isMatchWithFilter(#self)`. Output paths are rooted at `/java/`. |
| `judo-psm-generator-report-jasper-report` | The Jasper half. Per report type it emits `{Type}Master.jrxml`, `{Type}Sub.jrxml` (the sub-report a collection relation renders through) and `{Type}DataAdapter.jrdax`, all under `/resources/report/`; a copied `gitkeep` guarantees that directory exists even when nothing matches the filter. It also emits the localization bundles — a default `<Model>Localization.properties` plus one `<Model>Localization_<locale>.properties` per entry in the `#locales` parameter — both gated on `#shouldGenerateLocalizationProperties()`. |
| `judo-psm-generator-report-test` | The correctness gate: 23 Maven plugin executions run the full pipeline against the PSM models under `src/test/resources/model` (Northwind, SalesModel, AssociationRelationships and more), compile the generated `.jrxml` to `.jasper`, then fill and export real reports in PDF/HTML/CSV/XLSX to prove the templates produce Jasper-valid, renderable output. |

## Code instructions

1. First think through the problem, read the codebase for relevant files.
2. Before you make any major changes, check in with me and I will verify the plan.
3. Please every step of the way just give me a high level explanation of what changes you made.
4. Make every task and code change you do as simple as possible. We want to avoid making any massive or complex changes. Every change should impact as little code as possible. Everything is about simplicity.
5. Maintain a documentation file that describes how the architecture of the app works inside and out.
6. Never speculate about code you have not opened. If the user references a specific file, you MUST read the file before answering. Make sure to investigate and read relevant files BEFORE answering questions about the codebase. Never make any claims about code before investigating unless you are certain of the correct answer — give grounded and hallucination-free answers.
7. For implementation use TDD (Test-Driven Development): write or update tests first to define the expected behaviour, verify they fail, then write the minimal implementation to make them pass.
8. Use DRY (Don't Repeat Yourself): extract reusable logic into separate classes, utilities, or components. If the same pattern appears in multiple places, refactor it into a shared helper.

## Build commands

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

### Maven profiles

| Profile | Purpose |
|---------|---------|
| `modules` | Default profile — includes all four modules (active unless `-DskipModules=true`) |
| `sign-artifacts` | Signs artifacts with GPG via `sign-maven-plugin` |
| `release-dummy` | Deploys to a local `/tmp/` directory for testing |
| `release-judong` | Deploys to JudoNG Nexus repository (`nexus.judo.technology`) |
| `release-central` | Deploys to Maven Central via Sonatype OSSRH |
| `generate-github-asciidoc-diagrams` | Generates PNG diagrams from AsciiDoc using PlantUML |
| `update-source-code-license` | Updates EPL-2.0 license headers in source files |

## Where things live

The root `pom.xml` is the parent POM: dependency versions, plugin management,
and every profile above. Test logging is configured by `logback-test.xml` at the
repo root; the Maven wrapper version is pinned in
`.mvn/wrapper/maven-wrapper.properties`.

Inside each template module the same three shapes recur:
`src/main/resources/psm-report.yaml` declares that module's templates (`name`,
`templateName`, `factoryExpression`, `pathExpression`, `conditionExpression`,
`actorTypeBased`, sometimes `copy: true` for verbatim files);
`src/main/resources/**/*.hbs` are the Handlebars templates; and in `common`,
`src/main/java/**/*Helper.java` are the `@TemplateHelper` classes those
templates call.

CI lives under `.github/workflows/` — `build.yml` is the main develop-branch
pipeline, `release.yml` the manual release workflow, `merge-pr-tagged.yml`
merges PRs by version tag, and `bump-version.yml` performs version bumps.
Dependency updates are configured in `.github/dependabot.yml`.

## Technology stack

### Core technologies
- **Java 21** — Target language and runtime
- **Handlebars 4.1.2** (`com.github.jknack:handlebars`) — Template engine for code generation
- **JasperReports 6.20.5** (`net.sf.jasperreports:jasperreports`) — Report generation framework
- **OpenPDF 1.3.30** — PDF rendering (replaces iText)
- **Spring Expression Language 5.0.0** — Expression evaluation within templates
- **Google Guava 30.0** — Caching (`LoadingCache`) in helper classes
- **Lombok 1.18.48** — Boilerplate reduction in helper classes

### JUDO platform dependencies
- `judo-meta-psm` — PSM metamodel (EMF-based)
- `judo-generator-commons` — Base template helper infrastructure (`StaticMethodValueResolver`, `@TemplateHelper`, `@ContextAccessor`)
- `judo-dao-api` — Data Access Object API
- `judo-sdk-common` — SDK common utilities
- `judo-dispatcher-api` — Dispatcher API

### Build & quality
- **Maven 3.9.4** with `flatten-maven-plugin` for CI-friendly `${revision}` versioning
- **JUnit Jupiter 5.6.2** — Test framework
- **JaCoCo 0.8.16** — Code coverage
- **SonarQube** (`sonar-maven-plugin`) — Code quality analysis
- **maven-bundle-plugin 5.1.2** — OSGi bundle generation
- **jasperreports-plugin 3.5.1** — Compiles `.jrxml` → `.jasper` at build time

## Development environment

**Required:**
- Java 21 JDK
- Maven 3.9.4+ (or use the included `./mvnw` wrapper)

**IDE setup:**
- `.vscode/settings.json` and `.zed/settings.json` are provided with Java format disabled, auto-build disabled, and Maven source download enabled
- The `.gitignore` excludes `.vscode` — IDE settings are local

## Git workflow

- **Main branch:** `develop`
- **Release branch:** `master` (latest stable release)
- **Versioning:** CI-friendly `${revision}` — development builds use `major.minor.qualifier.date_commitId_branchName` format; release builds use clean `major.minor.qualifier`
- **Branch naming:** `feature/JNG-xxx_summary`, `bugfix/JNG-xxx_summary`, `hotfix/JNG-xxx_summary`
- **Rule:** Every commit must include a JIRA ticket number (`JNG-xxx`)
- **Forking model:** Contributors fork the repo and submit PRs

## Important notes

1. Helper classes in `report-common` use the `@TemplateHelper` annotation and extend `StaticMethodValueResolver` — this is the convention for all Handlebars helpers in the JUDO generator ecosystem
2. `StoredVariableHelper` is the only `@ContextAccessor` class — it uses `ThreadLocal` to expose template parameters (`apiPrefix`, `reportPrefix`, `reportFqNameFilter`, `locales`) to all helper methods
3. The generator filters `TransferObjectType` instances from the PSM model, excluding actor types, query customizers, metadata types, and access points — see `ModelHelper.allReportTransferObjectType()` and `ObjectTypeHelper` for the filtering logic
4. Several helpers use Guava `LoadingCache` for performance (particularly `JavaNamespaceHelper` and `ObjectTypeHelper`) — be aware of caching when debugging naming issues
5. The test module declares 23 separate Maven plugin executions, each targeting a different PSM test model — add new test models by creating a new execution in `judo-psm-generator-report-test/pom.xml`
6. Generated `.jrxml` files must be compiled to `.jasper` by the `jasperreports-plugin` before they can be used at runtime — this happens automatically during the Maven build
7. UUID generation for report elements uses Type 5 (SHA-1 based) UUIDs via `UUIDType5` to produce deterministic, reproducible identifiers
8. Four output formats are supported at runtime — PDF, HTML, CSV and XLSX — selected through the `ReportUtil.OutputType` argument of the generated `generate{Type}Report(...)` methods

## Related documentation

- [README.md](README.md) — Usage example and architecture overview
- [CONTRIBUTING.md](CONTRIBUTING.md) — How to contribute, build, and submit PRs
- [.github/CIFLOW.md](.github/CIFLOW.md) — CI/CD pipeline and branching strategy details
- [judo-psm-archetype](https://github.com/BlackBeltTechnology/judo-psm-archetype) — Parent archetype documentation
- [judo-community CONTRIBUTING](https://github.com/BlackBeltTechnology/judo-community/blob/develop/CONTRIBUTING.adoc) — Community contribution guidelines

<!-- dox-doctrine -->
## Documentation Update Protocol (WRITE discipline)

Per-directory `AGENTS.md` files form a tree. Each directory `AGENTS.md` is the
per-file record for the files in that directory. This module-root `AGENTS.md`
holds doctrine + architecture pointers only — never a per-file index.

**Keep the root lean.** This file loads into every agent turn — every byte costs
tokens on every turn. A verbose root file buries the rules the model must follow
(signal dilution) and measurably degrades adherence; a lean file keeps doctrine
salient. Default assumption: your update does NOT belong in the root — route it
by the table below.

**Route every doc update by kind:**

| Kind of update | Goes in |
|---|---|
| New file in a directory, or its per-file detail / change history | Nearest directory `AGENTS.md`. Add a `` | `<basename>` | <purpose> | `` row, path-alphabetical. |
| Data flow, protocol, architecture rationale | `docs/architecture.md` or a `docs/<topic>.md` |
| End-user / developer setup | `README.md` |
| Cross-cutting rule every agent needs every turn (rare) | this module-root `AGENTS.md` |

**Read before editing (chain walk).** Before editing a file, read the nearest
`AGENTS.md` chain root→leaf so you know the file's recorded purpose, contracts,
and change history. Do not edit blind.

**Update after editing (closeout pass).** After changing a file, update its row
in the nearest directory `AGENTS.md`: find the file's row, update its purpose in
place; if absent, add it in path-alphabetical order. New directory → scaffold
its `AGENTS.md`. One row per file. The purpose carries a one-line summary, key
exported symbols, contracts/invariants, and `See change: <id>` history.

**Row style (caveman).** Short declarative fragments. Drop articles. Subject →
verb → object, present tense. One fact per row. Prefer concrete tokens (paths,
symbols, env vars) over prose. Keep identifiers verbatim.

**Size rule — split an over-large directory `AGENTS.md` file-based.** pi
auto-injects a directory `AGENTS.md` on every turn when cwd sits at/below it, so
an over-large directory `AGENTS.md` is not supported. Split it file-based: a row
exceeding the length threshold promotes to a per-file `<File>.AGENTS.md`
sidecar carrying that file's full detail (including every `See change:`). The
sidecar is pull-only — its name is not `AGENTS.md`, so pi never auto-injects it
— yet it stays search-indexed (`agents` doc_type). The directory `AGENTS.md`
keeps a one-line summary plus a `→ see `<File>.AGENTS.md`` pointer. Rows within
the threshold stay verbatim (lossless).

## Finding docs (READ discipline)

`kb_*` tools are faster and cheaper than raw search — they return a one-line
purpose + key exports per file, not raw bytes. **This fires on the ACTION, not
the intent** — before you `grep`/`rg` for a symbol, `cat`/read a file to learn
what it does, or chase an import, the kb call goes first. It fires **even
mid-task when you already know the file**; knowing the file does not exempt you.
When your reflex is the left column, run the right column instead:

| You're about to… | Do this FIRST instead |
|---|---|
| `grep -rn "SymbolName" src/` — find where a fn / type / const lives | `kb_search --doc-type agents "SymbolName"` — tree indexes key exports per file |
| `grep -rn "feature\|topic" src/` — how does X work / where's X handled | `kb_search "feature topic"` |
| `cat` / read a file just to learn its purpose before editing | `kb agents <path>` — one-line purpose + exports + change history |
| chase imports / callers across files | `kb_neighbors <path\|heading>` |
| read one doc section in full | `kb_get <path> <section>` |

**Fall-through (explicit):** if the kb call returns nothing relevant, `rg` /
source read is allowed — then add the missing directory `AGENTS.md` row per the
WRITE discipline. kb does NOT replace grep; it goes first.

## commons-lang3 (JNG-6430)

Helpers use `org.apache.commons.lang3.StringUtils` (`capitalize`/`uncapitalize`); root `pom.xml` shared `<dependencies>` adds `commons-lang3:3.14.0` next to `handlebars`. Was handlebars' shaded `com.github.jknack.handlebars.internal.lang3`, absent in handlebars 4.4.0 → `NoClassDefFoundError` when a newer handlebars wins on the generator classpath.

<!-- dox-check -->
## Pull request check for `AGENTS.md` rows

Which files need a row: files in a directory that has an `AGENTS.md`. Files in the repository root need none, and files
in an existing directory without an `AGENTS.md` need none until it gets one; never add them to this file. A new source
directory gets its own `AGENTS.md`. Without the `kb_*` tools, search with `rg` and read the files directly.

`.github/workflows/dox.yml` reports on a pull request: a changed file whose row was not updated, a deleted file that still
has a row, and in `src/` also a new file without a row, a new directory without an `AGENTS.md`, and a new row that
names a missing file. It does not ask for changes to `pom.xml` rows. With `--mode warn` in the workflow it only reports, with `--mode fail` it fails the pull request.
Run it before you push: `python3 .github/scripts/check-dox.py --base origin/develop` (`origin/master` in a repository
without `develop`).

Rows still right after the change? End a commit message with an empty line and then this line:
`Dox-Unchanged: <reason>`
It counts for every unchanged row of the pull request, so read them all first.
