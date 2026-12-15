package com.jasper.mb.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 知识点：{@code <discriminator>/<case>} 与 {@code @TypeDiscriminator/@Case} 的目标子类。
 *
 * <p>按 {@code mb_user.kind} 列的取值（VIP / NORMAL）把同一张表的数据映射成
 * 不同的 Java 类型。{@code vipLevel} 复用 {@code opt_version} 列作演示，
 * 真实业务里应由独立列提供。</p>
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class VipUser extends User {

    private Integer vipLevel;
}
