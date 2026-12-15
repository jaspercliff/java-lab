package com.jasper.pojo.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户表：账号、画像、安全、登录、签到、积分、偏好
 * </p>
 *
 * @author jasper
 * @since 2026-09-08
 */
@Getter
@Setter
@ToString
@TableName(value = "sys_user", schema = "public")
public class SysUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 部门ID
     */
    @TableField("dept_id")
    private Long deptId;

    /**
     * 登录用户名（唯一）
     */
    @TableField("username")
    private String username;

    /**
     * 密码（哈希存储）
     */
    @TableField("password")
    private String password;

    /**
     * 昵称
     */
    @TableField("nickname")
    private String nickname;

    /**
     * 真实姓名
     */
    @TableField("real_name")
    private String realName;

    /**
     * 头像
     */
    @TableField("avatar")
    private String avatar;

    /**
     * 邮箱
     */
    @TableField("email")
    private String email;

    /**
     * 手机号
     */
    @TableField("phone")
    private String phone;

    /**
     * 手机国际区号
     */
    @TableField("country_code")
    private String countryCode;

    /**
     * 性别：0-未知，1-男，2-女
     */
    @TableField("gender")
    private Short gender;

    /**
     * 生日
     */
    @TableField("birthday")
    private LocalDate birthday;

    /**
     * 个性签名
     */
    @TableField("signature")
    private String signature;

    /**
     * 账号状态：0-禁用，1-正常，2-锁定，3-待激活
     */
    @TableField("status")
    private Short status;

    /**
     * 用户类型：0-系统用户，1-普通用户，2-访客
     */
    @TableField("user_type")
    private Short userType;

    /**
     * 当前积分余额
     */
    @TableField("points")
    private Integer points;

    /**
     * 累计签到天数
     */
    @TableField("total_checkin_days")
    private Integer totalCheckinDays;

    /**
     * 当前连续签到天数
     */
    @TableField("continuous_checkin_days")
    private Integer continuousCheckinDays;

    /**
     * 历史最大连续签到天数
     */
    @TableField("max_continuous_checkin_days")
    private Integer maxContinuousCheckinDays;

    /**
     * 最后签到日期
     */
    @TableField("last_checkin_date")
    private LocalDate lastCheckinDate;

    /**
     * 最后签到时间
     */
    @TableField("last_checkin_at")
    private LocalDateTime lastCheckinAt;

    /**
     * 累计登录次数
     */
    @TableField("login_count")
    private Integer loginCount;

    /**
     * 连续登录失败次数
     */
    @TableField("failed_login_count")
    private Integer failedLoginCount;

    /**
     * 最后登录时间
     */
    @TableField("last_login_at")
    private LocalDateTime lastLoginAt;

    /**
     * 最后登录IP
     */
    @TableField("last_login_ip")
    private String lastLoginIp;

    /**
     * 锁定截止时间
     */
    @TableField("locked_until")
    private LocalDateTime lockedUntil;

    /**
     * 密码最后修改时间
     */
    @TableField("password_updated_at")
    private LocalDateTime passwordUpdatedAt;

    /**
     * 是否启用多因素认证
     */
    @TableField("mfa_enabled")
    private Boolean mfaEnabled;

    /**
     * 多因素认证方式：TOTP / SMS / EMAIL
     */
    @TableField("mfa_type")
    private String mfaType;

    /**
     * 多因素认证密钥（加密存储）
     */
    @TableField("mfa_secret")
    private String mfaSecret;

    /**
     * 注册来源：WEB / APP / MINI_PROGRAM / ADMIN
     */
    @TableField("register_source")
    private String registerSource;

    /**
     * 注册IP
     */
    @TableField("register_ip")
    private String registerIp;

    /**
     * 用户时区
     */
    @TableField("timezone")
    private String timezone;

    /**
     * 区域设置
     */
    @TableField("locale")
    private String locale;

    /**
     * 界面语言
     */
    @TableField("language")
    private String language;

    /**
     * 界面主题
     */
    @TableField("theme")
    private String theme;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 是否删除：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("is_deleted")
    private Short isDeleted;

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
