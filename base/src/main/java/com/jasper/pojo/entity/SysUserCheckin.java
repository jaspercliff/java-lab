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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * <p>
 * 用户签到记录表
 * </p>
 *
 * @author jasper
 * @since 2026-09-08
 */
@Getter
@Setter
@ToString
@TableName(value = "sys_user_checkin", schema = "public")
public class SysUserCheckin implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 签到记录ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @TableField("user_id")
    private Long userId;

    /**
     * 签到规则ID
     */
    @TableField("rule_id")
    private Long ruleId;

    /**
     * 签到日期（同一用户同一天唯一）
     */
    @TableField("checkin_date")
    private LocalDate checkinDate;

    /**
     * 签到时间
     */
    @TableField("checkin_at")
    private LocalDateTime checkinAt;

    /**
     * 签到类型：1-正常签到，2-补签
     */
    @TableField("checkin_type")
    private Short checkinType;

    /**
     * 本次奖励积分
     */
    @TableField("reward_points")
    private Integer rewardPoints;

    /**
     * 截至本次签到的连续天数
     */
    @TableField("continuous_days")
    private Integer continuousDays;

    /**
     * 签到来源：WEB / APP / MINI_PROGRAM
     */
    @TableField("checkin_source")
    private String checkinSource;

    /**
     * 签到IP
     */
    @TableField("checkin_ip")
    private String checkinIp;

    /**
     * 签到纬度
     */
    @TableField("latitude")
    private BigDecimal latitude;

    /**
     * 签到经度
     */
    @TableField("longitude")
    private BigDecimal longitude;

    /**
     * 备注
     */
    @TableField("remark")
    private String remark;

    /**
     * 创建时间
     */
    @TableField("created_at")
    private LocalDateTime createdAt;
}
