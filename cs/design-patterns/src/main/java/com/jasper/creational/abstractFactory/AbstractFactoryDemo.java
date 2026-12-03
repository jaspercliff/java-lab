package com.jasper.creational.abstractFactory;

/**
 * @author jasper
 * @since 2026-12-03 <br>
 */
public final class AbstractFactoryDemo {

    private AbstractFactoryDemo() {}

    public static void main(final String[] args) {
        // 切换数据库只改这一行，连接与方言始终来自同一族
        final DbComponentFactory factory = new MysqlComponentFactory();

        final DbConnection connection = factory.createConnection();
        final SqlDialect dialect = factory.createDialect();

        System.out.println(connection.url());
        System.out.println(dialect.pageSql("orders", 20, 10));

        PostgreComponentFactory postgreComponentFactory = new PostgreComponentFactory();
        DbConnection connection2 = postgreComponentFactory.createConnection();
        SqlDialect dialect2 = postgreComponentFactory.createDialect();
        System.out.println(connection2.url());
        System.out.println(dialect2.pageSql("orders", 20, 10));
    }
}
