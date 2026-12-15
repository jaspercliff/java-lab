package com.jasper.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户第三方账号绑定表
 * </p>
 *
 * @author jasper
 * @since 2026-09-08
 */
@Getter
@Setter
@ToString
@TableName(value = "sys_user_social", schema = "public")
public class SysUserSocial implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 绑定ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 第三方平台：WECHAT / QQ / GITHUB / ALIPAY
     */
    @TableField("provider")
    private String provider;

    /**
     * 第三方平台内的用户唯一标识
     */
    @TableField("open_id")
    private String openId;

    /**
     * 第三方平台跨应用统一标识
     */
    @TableField("union_id")
    private String unionId;

    /**
     * 第三方昵称
     */
    @TableField("nickname")
    private String nickname;

    /**
     * 第三方头像
     */
    @TableField("avatar")
    private String avatar;

    /**
     * 绑定时间
     */
    @TableField("bind_at")
    private LocalDateTime bindAt;

    /**
     * 最近登录时间
     */
    @TableField("last_login_at")
    private LocalDateTime lastLoginAt;

    /**
     * 状态：0-禁用，1-正常
     */
    @TableField("status")
    private Short status;

    /**
     * 创建人
     */
    @TableField("created_by")
    private String createdBy;

    /**
     * 更新人
     */
    @TableField("updated_by")
    private String updatedBy;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @TableField("updated_at")
    private LocalDateTime updatedAt;

    /**
     * 乐观锁版本号
     */
    @Version
    @TableField("version")
    private Integer version;
}
