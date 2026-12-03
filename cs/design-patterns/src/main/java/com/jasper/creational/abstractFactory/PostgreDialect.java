package com.jasper.creational.abstractFactory;

/**
 * @author jasper
 * @since 2026-12-03 <br/>
 */
public final class PostgreDialect implements SqlDialect {

    @Override
    public String pageSql(final String table, final int offset, final int size) {
        return "SELECT * FROM " + table + " LIMIT " + size + " OFFSET " + offset;
    }
}

