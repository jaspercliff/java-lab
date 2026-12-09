package com.jasper.behavioral.visitor;

public class VisitorDemo {

    public static void main(String[] args) {
        // 构建对象结构：目录树，叶子是文件
        Directory root = new Directory("root");
        Directory src = new Directory("src");
        src.add(new File("Main.java", 1024));
        src.add(new File("App.java", 512));
        root.add(src);
        root.add(new File("README.md", 256));

        // 访问者 1：统计文件总大小
        SizeCalculator sizeCalculator = new SizeCalculator();
        root.accept(sizeCalculator);
        System.out.println("总大小: " + sizeCalculator.getTotalSize() + " bytes");

        // 访问者 2：打印目录结构
        StructurePrinter printer = new StructurePrinter();
        root.accept(printer);
        System.out.println(printer.getTree());
    }
}
