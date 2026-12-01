package com.jasper.creational.singleton;

public class DoubleCheckSingle {
    /** volatile 保证顺序 确保初始化在 instance被引用之前。 防止指令重新排序 */
    private static volatile DoubleCheckSingle instance;

    private DoubleCheckSingle() {}

    /**
     * 第二次检查就是防止获取锁和成功获取锁之间对象已经完成了实例化
     *
     * @return instance
     */
    public static DoubleCheckSingle getInstance() {
        // 避免实例已经创建后，每次调用都进入同步代码块
        if (instance == null) {
            synchronized (DoubleCheckSingle.class) {
                if (instance == null) {
                    instance = new DoubleCheckSingle();
                }
            }
        }
        return instance;
    }
}
