package com.jasper.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户登录日志表
 * </p>
 *
 * @author jasper
 * @since 2026-09-08
 */
@Getter
@Setter
@ToString
@TableName(value = "sys_login_log", schema = "public")
public class SysLoginLog implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 日志ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID（用户名不存在时可为 NULL）
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 登录用户名
     */
    @TableField("username")
    private String username;

    /**
     * 登录方式：1-密码，2-短信验证码，3-第三方授权，4-扫码，5-刷新令牌
     */
    @TableField("login_type")
    private Short loginType;

    /**
     * 登录IP
     */
    @TableField("login_ip")
    private String loginIp;

    /**
     * 浏览器 User-Agent
     */
    @TableField("user_agent")
    private String userAgent;

    /**
     * 浏览器
     */
    @TableField("browser")
    private String browser;

    /**
     * 操作系统
     */
    @TableField("os")
    private String os;

    /**
     * 设备类型
     */
    @TableField("device_type")
    private String deviceType;

    /**
     * 结果：0-失败，1-成功
     */
    @TableField("status")
    private Short status;

    /**
     * 结果描述 / 失败原因
     */
    @TableField("message")
    private String message;

    /**
     * 登录时间
     */
    @TableField("login_at")
    private LocalDateTime loginAt;
}
