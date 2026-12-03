package com.jasper.creational.factoryMethod;

/**
 * @author jasper
 * @since 2026-12-03 <br/>
 */
public final class ExcelReportExporter implements ReportExporter {

    @Override
    public void export(final String reportName) {
        System.out.println("导出 Excel 报表：" + reportName);
    }
}

