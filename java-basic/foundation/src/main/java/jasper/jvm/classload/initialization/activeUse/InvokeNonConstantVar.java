package jasper.jvm.classload.initialization.activeUse;

/**
 * @author jasper
 * @since 2026-11-26 15:56:00 <br>
 *     读取或修改非编译期常量的静态变量
 */
public class InvokeNonConstantVar {
    public static void main(String[] args) {
        int age = User.age;
        System.out.println(age);
    }
}
