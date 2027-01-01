# AGENTS.md — `judo-psm-generator-report-jasper-java/src/main/resources/java/report`

Handlebars templates that generate the Java report classes per DTO: the data factory for sample records, the data source, the data source provider for JasperReports, and the report entry point.

| File | Purpose |
| --- | --- |
| `dataFactory.java.hbs` | Template for `*DataFactory`: `create*()` fills a map with a random UUID `__identifier`, one `PrimitiveFactory` value per attribute and one nested factory call per embedded relation, then calls `from(dto)`. Collection relations get 40 items through `create*Collection(40)`. |
| `dataSource.java.hbs` | Template for `*DataSource`: extends `AbstractDataSource` and fills an `ImmutableList` from no bean, one bean or a collection. `ImmutableList.copyOf` rejects null elements. |
| `dataSourceProvider.java.hbs` | Template for `*DataSourceProvider`: `create` returns a data source of 40 generated records. `getFields` builds one `ReportField` per report attribute and returns a `JRField[]`. `dispose` does nothing. |
| `report.java.hbs` | Template for `*Report`: overloads that write to a `File` or an `OutputStream`, a default `REPORT_LOCALE`, and a sub-report path parameter per collection relation. Fills through `ReportUtil.generateReport` with the master name `*Master`. The `File` overload wraps IOException in RuntimeException. |
