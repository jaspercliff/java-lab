package com.jasper.creational.factoryMethod;

/**
 * @author jasper
 * @since 2026-12-03 <br/>
 */
public final class PdfReportExporter implements ReportExporter {

    @Override
    public void export(final String reportName) {
        System.out.println("导出 PDF 报表：" + reportName);
    }
}

