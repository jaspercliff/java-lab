package com.jasper.creational.abstractFactory;

/**
 * @author jasper
 * @since 2026-12-03 <br/>
 */
public final class MysqlConnection implements DbConnection {

    @Override
    public String url() {
        return "jdbc:mysql://localhost:3306/app";
    }
}

