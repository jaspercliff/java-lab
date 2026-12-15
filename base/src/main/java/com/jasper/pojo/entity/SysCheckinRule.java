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
 * 签到规则表
 * </p>
 *
 * @author jasper
 * @since 2026-09-08
 */
@Getter
@Setter
@ToString
@TableName(value = "sys_checkin_rule", schema = "public")
public class SysCheckinRule implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 规则ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 规则编码
     */
    @TableField("rule_code")
    private String ruleCode;

    /**
     * 规则名称
     */
    @TableField("rule_name")
    private String ruleName;

    /**
     * 签到类型：1-每日签到，2-活动签到
     */
    @TableField("checkin_type")
    private Short checkinType;

    /**
     * 每次签到奖励积分
     */
    @TableField("daily_reward_points")
    private Integer dailyRewardPoints;

    /**
     * 连续签到满周期后的额外奖励积分
     */
    @TableField("continuous_reward_points")
    private Integer continuousRewardPoints;

    /**
     * 连续签到奖励周期（天）
     */
    @TableField("continuous_cycle_days")
    private Integer continuousCycleDays;

    /**
     * 是否允许补签
     */
    @TableField("makeup_enabled")
    private Boolean makeupEnabled;

    /**
     * 每月最多补签次数
     */
    @TableField("makeup_max_times_per_month")
    private Integer makeupMaxTimesPerMonth;

    /**
     * 生效开始日期
     */
    @TableField("effective_start_date")
    private LocalDate effectiveStartDate;

    /**
     * 生效结束日期
     */
    @TableField("effective_end_date")
    private LocalDate effectiveEndDate;

    /**
     * 状态：0-禁用，1-正常
     */
    @TableField("status")
    private Short status;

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
