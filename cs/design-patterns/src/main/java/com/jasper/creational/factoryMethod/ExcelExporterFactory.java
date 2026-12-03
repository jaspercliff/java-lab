package com.jasper.creational.factoryMethod;

/**
 * @author jasper
 * @since 2026-12-03 <br/>
 */
public final class ExcelExporterFactory implements ReportExporterFactory {

    @Override
    public ReportExporter create() {
        // 实际项目中这里可以注入模板路径、样式配置等依赖
        return new ExcelReportExporter();
    }
}

