# Contributing to JUDO PSM Report Generator

This guide covers everything you need to get started contributing to the JUDO PSM Report Generator project.

## Development Environment

### Required Tools

| Tool | Version | Notes |
|------|---------|-------|
| Java JDK | 21 | LTS release required |
| Maven | 3.9.4+ | Maven wrapper (`./mvnw`) is included in the repository |

Make sure your environment complies with the requirements in the parent project's [CONTRIBUTING guide](https://github.com/BlackBeltTechnology/judo-community/blob/develop/CONTRIBUTING.adoc).

## Code Structure

This project is a multi-module Maven project that generates JasperReports reporting solutions from PSM models. The modules are:

| Module | What you'll find there |
|--------|----------------------|
| `judo-psm-generator-report-common` | Handlebars helper classes (`@TemplateHelper`) used by templates |
| `judo-psm-generator-report-jasper-java` | `.hbs` templates that produce Java source files |
| `judo-psm-generator-report-jasper-report` | `.hbs` templates that produce `.jrxml` report definitions |
| `judo-psm-generator-report-test` | Integration tests with 20+ PSM models |

> **Tip:** If you're modifying template helpers, changes to `report-common` will affect both the Java and JRXML template modules. Run the full test suite to catch regressions.

## Build Commands

```bash
# Run all tests
./mvnw clean test

# Full build (compile, test, install to local repo)
./mvnw clean install

# Build a single module
./mvnw clean install -pl judo-psm-generator-report-common
```

## Submitting an Issue

Before opening an issue, search the [issue tracker](https://github.com/BlackBeltTechnology/judo-psm-generator-report/issues) — your problem may already be reported or resolved.

When filing a bug report, include:

- Output of `java -version` and `mvn -version`
- The relevant `pom.xml` or `.flattened-pom.xml`
- A minimal reproduction case (a use-case that fails)

A minimal reproduction helps us confirm the bug quickly and fix the right problem. We will ask for one if it's not included.

File new issues using the [issue form](https://github.com/BlackBeltTechnology/judo-psm-generator-report/issues/new/choose).

## Submitting a Pull Request

This project follows [GitHub's standard forking model](https://guides.github.com/activities/forking/). Fork the repository, make your changes on a feature branch, and submit a pull request.

### Branch Naming

Branches must reference a JIRA ticket:

- Feature branches: `feature/JNG-xxx_short_summary`
- Bugfix branches: `bugfix/JNG-xxx_short_summary`
- Support branches: `support/JNG-xxx_short_summary`

> **Important:** Every commit must include a JIRA ticket number (`JNG-xxx`).

### PR Checklist

Before submitting, make sure:

- [ ] `./mvnw clean install` passes
- [ ] The commit message includes the JIRA ticket number
- [ ] New helper methods have test coverage via the integration test module
- [ ] Template changes produce valid Java / JRXML output
