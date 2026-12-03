package com.jasper.creational.factoryMethod;

/**
 * @author jasper
 * @since 2026-12-03 <br/>
 */
public final class PdfExporterFactory implements ReportExporterFactory {

    @Override
    public ReportExporter create() {
        return new PdfReportExporter();
    }
}

