# AGENTS.md — `judo-psm-generator-report-common/src/main/resources`

Shared generator resources of the JasperReports generator: the header fragment every generated report file includes, and the template registry file.

| File | Purpose |
| --- | --- |
| `fragment.header.hbs` | Header fragment included by every generated report file: generated-class banner, `factoryExpression` and `pathExpression` of `template`, `templateBaseUri` under `isDebugPrint`, and the `isGeneratePayloadValidator` and `isGenerateOptionalTypes` flags. |
| `psm-report.yaml` | Registry file with one key, `templates:`, and no entries, so it lists no templates. |
