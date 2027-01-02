# AGENTS.md — `judo-psm-generator-report-common/src/main/resources`

Shared generator resources of the JasperReports generator: the header fragment the generated Java files include, and the template registry file.

| File | Purpose |
| --- | --- |
| `fragment.header.hbs` | Header fragment included by the Java templates of the jasper-java module (not by the jasper-report ones): generated-class banner, `factoryExpression` and `pathExpression` of `template`, `templateBaseUri` under `isDebugPrint`, and the `isGeneratePayloadValidator` and `isGenerateOptionalTypes` flags. |
| `psm-report.yaml` | Registry file with one key, `templates:`, and no entries, so it lists no templates. |
