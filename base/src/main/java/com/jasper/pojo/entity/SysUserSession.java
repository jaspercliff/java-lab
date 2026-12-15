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
 * 用户登录会话表
 * </p>
 *
 * @author jasper
 * @since 2026-09-08
 */
@Getter
@Setter
@ToString
@TableName(value = "sys_user_session", schema = "public")
public class SysUserSession implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 会话ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 会话标识（JWT jti / Session ID）
     */
    @TableField("session_id")
    private String sessionId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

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
     * 设备类型：PC / MOBILE / TABLET
     */
    @TableField("device_type")
    private String deviceType;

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
     * 登录时间
     */
    @TableField("login_at")
    private LocalDateTime loginAt;

    /**
     * 最后访问时间
     */
    @TableField("last_access_at")
    private LocalDateTime lastAccessAt;

    /**
     * 过期时间
     */
    @TableField("expires_at")
    private LocalDateTime expiresAt;

    /**
     * 退出时间
     */
    @TableField("logout_at")
    private LocalDateTime logoutAt;

    /**
     * 是否在线
     */
    @TableField("is_online")
    private Boolean online;
}
