# AGENTS.md — `judo-psm-generator-report-jasper-report/src/main/resources/jasper`

Templates for the JasperReports sources generated per DTO: the data adapter XML, the master and sub-report `.jrxml` files and the localisation bundle. A `gitkeep` placeholder is copied into the generated output.

| File | Purpose |
| --- | --- |
| `data-adapter.jrdax.hbs` | Template for the `*DataAdapter` XML: a `providerDataAdapter` named Dto + `DataAdapter` with provider class Dto + `DataSourceProvider`. |
| `gitkeep` | Empty placeholder (a single newline). The module psm-report.yaml entry report-placeholder copies it to `/resources/report/.gitkeep` in the generated output. |
| `localization.properties.hbs` | Template for the report localisation bundle: only a `# key = value` comment is emitted, so it holds no message keys. |
| `master-report.jrxml.hbs` | Template for the master JRXML of each DTO: one group per record, a `subDataset` and a `subreport` per collection relation, and fields per attribute. Both page-footer text fields share one `transferUuid5` value. The sub-report path default points into `/src/main/resources`. |
| `sub-report.jrxml.hbs` | Template for the Dto + `Sub` sub-report: `__identifier` and attribute fields, and a static `ID` header with one detail text field. Labels are hard-coded in English. |
