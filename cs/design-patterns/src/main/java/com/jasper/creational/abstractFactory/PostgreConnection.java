package com.jasper.creational.abstractFactory;

/**
 * @author jasper
 * @since 2026-12-03 <br/>
 */
public final class PostgreConnection implements DbConnection {

    @Override
    public String url() {
        return "jdbc:postgresql://localhost:5432/app";
    }
}

