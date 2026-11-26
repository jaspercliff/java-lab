package jasper.jvm.classload.initialization.activeUse;

/**
 * @author jasper
 * @since 2026-11-26 <br>
 */
public class User {
    public static int age = 18;

    static {
        System.out.println("User 初始化");
    }

    public static void hello() {
        System.out.println("hello");
    }
}
