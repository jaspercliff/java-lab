package jasper.jvm.classload.initialization.activeUse;

import com.jasper.pojo.entity.SysUser;

/**
 * @author jasper
 * @since 2026-11-26 15:51:07 <br>
 *     第一次创建 User 对象时，会先初始化 User 类，然后才创建对象
 */
public class NewDemo {
    public static void main(String[] args) {
        SysUser sysUser = new SysUser();
        System.out.println(sysUser);
    }
}
