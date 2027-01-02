# AGENTS.md — `judo-psm-generator-report-jasper-java/src/main/resources/java/utils`

Handlebars templates for the runtime utilities shipped with each generated report module: the generic data source, random value factory, report field type and the report loading and export helper.

| File | Purpose |
| --- | --- |
| `AbstractDataSource.java.hbs` | Template for generic `AbstractDataSource<T>`, a `JRDataSource` over the `beans` collection. `getFieldValue` returns the string `1 Unknown: ` plus the field name for unknown String fields. `next()` keeps the previous record when a bean is neither a Map nor a `MapHolder`. |
| `PrimitiveFactory.java.hbs` | Template for `PrimitiveFactory`: random boolean, int, long, double and BigDecimal values, and words picked from a fixed `WORDS` list. `intValue(from, to)` excludes `to`. `word(num)` fails for num 0, because `nextInt(num)` rejects 0. |
| `ReportField.java.hbs` | Template for `ReportField`, a `JRBaseField` with name, description and value class. The two-argument constructor defaults the value class to String. |
| `ReportUtil.java.hbs` | Template for `ReportUtil`: loads or compiles `.jasper` reports, fills them and exports PDF, XLSX, CSV or HTML. `exportPdf` sets a `SimplePdfReportConfiguration` (page size to content) and a `SimplePdfExporterConfiguration` (encryption). `getReport` saves `<name>.jasper` but checks the cache for the name without that suffix, so it never reuses it. |
