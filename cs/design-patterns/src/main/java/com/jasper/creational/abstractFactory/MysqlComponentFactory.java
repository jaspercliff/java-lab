package com.jasper.creational.abstractFactory;

/**
 * @author jasper
 * @since 2026-12-03 <br/>
 */
public final class MysqlComponentFactory implements DbComponentFactory {

    @Override
    public DbConnection createConnection() {
        return new MysqlConnection();
    }

    @Override
    public SqlDialect createDialect() {
        return new MysqlDialect();
    }
}

