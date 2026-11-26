package jasper.jvm.classload.initialization.activeUse;

/**
 * @author jasper
 * @since 2026-11-26 <br>
 */
public class ClassLoadingDemo {

    public static int age = 18;

    static {
        System.out.println("静态代码块执行");
    }

    public static void main(String[] args) throws Exception {

        System.out.println("main 开始");

        // 执行 main 方法之前，JVM 已经初始化了 ClassLoadingDemo，所以静态代码块先执行。Class.forName() 此时不会再次初始化它
        Class.forName("jasper.basic.reflect.ClassLoadingDemo");

        System.out.println("age = " + age);
    }
}
