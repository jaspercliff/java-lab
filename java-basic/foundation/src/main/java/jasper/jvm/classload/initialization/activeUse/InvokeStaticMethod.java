package jasper.jvm.classload.initialization.activeUse;

/**
 * @author jasper
 * @since 2026-11-26 15:53:37 <br>
 *     调用静态方法之前，JVM 必须确保声明这个方法的类已经初始化
 */
public class InvokeStaticMethod {
    public static void main(String[] args) {
        User.hello();
    }
}
