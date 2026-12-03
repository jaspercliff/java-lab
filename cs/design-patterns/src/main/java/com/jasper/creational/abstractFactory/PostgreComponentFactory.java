package com.jasper.creational.abstractFactory;

/**
 * @author jasper
 * @since 2026-12-03 <br/>
 */
public final class PostgreComponentFactory implements DbComponentFactory {

    @Override
    public DbConnection createConnection() {
        return new PostgreConnection();
    }

    @Override
    public SqlDialect createDialect() {
        return new PostgreDialect();
    }
}

