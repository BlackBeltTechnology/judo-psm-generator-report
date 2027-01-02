# AGENTS.md — `judo-psm-generator-report-test/src/test/java/hu/blackbelt/judo/platform/northwind/esm/report/internationalOrderInfo`

Integration test of the generated `InternationalOrderInfo` report generated from the Northwind PSM sample model (the package path says `esm`), run for each output type.

| File | Purpose |
| --- | --- |
| `InternationalOrderInfoReportTest.java` | Four tests (`testInternationalOrderInfoPdf`, `testInternationalOrderInfoHtml`, `testInternationalOrderInfoCsv`, `testInternationalOrderInfoXlsx`) write the report into `target/test-classes` with a millisecond timestamp in the file name. None asserts that the file exists or has content. |
