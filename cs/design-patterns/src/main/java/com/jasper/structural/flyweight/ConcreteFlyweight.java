package com.jasper.structural.flyweight;

public class ConcreteFlyweight implements Flyweight {
    private final String intrinsicState; // 内部状态

    public ConcreteFlyweight(String intrinsicState) {
        this.intrinsicState = intrinsicState;
    }

    @Override
    public void operation(String extrinsicState) {
        System.out.println("使用字典项：" + intrinsicState + " | 参数：" + extrinsicState);
    }
}
