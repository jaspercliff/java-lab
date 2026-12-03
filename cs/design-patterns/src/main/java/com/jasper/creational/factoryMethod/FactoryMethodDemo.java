package com.jasper.creational.factoryMethod;

import java.util.List;

/**
 * @author jasper
 * @since 2026-12-03 <br/>
 */
public final class FactoryMethodDemo {

    private FactoryMethodDemo() {
    }

    public static void main(final String[] args) {
        final List<ReportExporterFactory> factories =
                List.of(new ExcelExporterFactory(), new PdfExporterFactory());

        for (final ReportExporterFactory factory : factories) {
            final ReportExporter exporter = factory.create();
            exporter.export("月度销售报表");
        }
    }
}

