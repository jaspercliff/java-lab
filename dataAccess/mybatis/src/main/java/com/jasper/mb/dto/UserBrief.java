package com.jasper.mb.dto;

import java.io.Serial;
import java.io.Serializable;

/**
 * 知识点：{@code <constructor>/<idArg>/<arg>} 与 {@code @ConstructorArgs/@Arg} 的目标类，
 * 只有带参构造器、没有无参构造器和 setter，强制 MyBatis 用构造器注入。
 *
 * <p>坑：按「位置」匹配时，&lt;arg&gt; 的声明顺序必须与构造器参数顺序一致；
 * 按「name」匹配（{@code argNameBasedConstructorAutoMapping=true}）则需要编译期
 * 加 {@code -parameters} 参数，否则参数名是 arg0/arg1。本工程用位置匹配。</p>
 */
public class UserBrief implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String userName;
    private final String nickName;

    public UserBrief(Long id, String userName, String nickName) {
        this.id = id;
        this.userName = userName;
        this.nickName = nickName;
    }

    public Long getId() {
        return id;
    }

    public String getUserName() {
        return userName;
    }

    public String getNickName() {
        return nickName;
    }

    @Override
    public String toString() {
        return "UserBrief{id=" + id + ", userName='" + userName + "', nickName='" + nickName + "'}";
    }
}
