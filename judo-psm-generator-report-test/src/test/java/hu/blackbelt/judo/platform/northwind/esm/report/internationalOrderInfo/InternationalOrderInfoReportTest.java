package hu.blackbelt.judo.platform.northwind.esm.report.internationalOrderInfo;

import hu.blackbelt.judo.psm.generator.sdk.core.test.report.northwind.utils.ReportUtil;
import org.junit.jupiter.api.Test;

import java.io.*;

import static hu.blackbelt.judo.psm.generator.sdk.core.test.report.northwind.services.internationalorderinfo.InternationalOrderInfoDataFactory.createInternationalOrderInfo;
import static hu.blackbelt.judo.psm.generator.sdk.core.test.report.northwind.services.internationalorderinfo.InternationalOrderInfoReport.generateInternationalOrderInfoReport;


public class InternationalOrderInfoReportTest {

    @Test
    public void testInternationalOrderInfoPdf() {
        generateInternationalOrderInfoReport(ReportUtil.OutputType.PDF,
                createInternationalOrderInfo(),
                new File("target" + File.separator + "test-classes" + File.separator + "orderInfoReport-" + Long.valueOf(System.currentTimeMillis()) + ".pdf"));
    }

    @Test
    public void testInternationalOrderInfoHtml() {
        generateInternationalOrderInfoReport(ReportUtil.OutputType.HTML,
                createInternationalOrderInfo(),
                new File("target" + File.separator + "test-classes" + File.separator + "orderInfoReport-" + Long.valueOf(System.currentTimeMillis()) + ".html"));
    }

    @Test
    public void testInternationalOrderInfoCsv() {
        generateInternationalOrderInfoReport(ReportUtil.OutputType.CSV,
                createInternationalOrderInfo(),
                new File("target" + File.separator + "test-classes" + File.separator + "orderInfoReport-" + Long.valueOf(System.currentTimeMillis()) + ".csv"));
    }

    @Test
    public void testInternationalOrderInfoXlsx() {
        generateInternationalOrderInfoReport(ReportUtil.OutputType.XLSX,
                createInternationalOrderInfo(),
                new File("target" + File.separator + "test-classes" + File.separator + "orderInfoReport-" + Long.valueOf(System.currentTimeMillis()) + ".xlsx"));
    }

}