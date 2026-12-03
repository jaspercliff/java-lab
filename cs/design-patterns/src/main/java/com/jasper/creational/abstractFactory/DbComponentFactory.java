package com.jasper.creational.abstractFactory;

/**
 * @author jasper
 * @since 2026-12-03 <br/>
 */
public interface DbComponentFactory {

    DbConnection createConnection();

    SqlDialect createDialect();
}

