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
 * 后台操作日志表
 * </p>
 *
 * @author jasper
 * @since 2026-09-08
 */
@Getter
@Setter
@ToString
@TableName(value = "sys_oper_log", schema = "public")
public class SysOperLog implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 日志ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 模块标题
     */
    @TableField("title")
    private String title;

    /**
     * 业务类型：0-其他，1-新增，2-修改，3-删除，4-授权，5-导出，6-导入
     */
    @TableField("business_type")
    private Short businessType;

    /**
     * 请求方法（类名.方法名）
     */
    @TableField("method")
    private String method;

    /**
     * HTTP 请求方式
     */
    @TableField("request_method")
    private String requestMethod;

    /**
     * 操作人类别：1-用户，2-系统，3-定时任务
     */
    @TableField("operator_type")
    private Short operatorType;

    /**
     * 操作人用户ID
     */
    @TableField("oper_user_id")
    private Long operUserId;

    /**
     * 操作人名称
     */
    @TableField("oper_name")
    private String operName;

    /**
     * 操作人部门名称
     */
    @TableField("dept_name")
    private String deptName;

    /**
     * 请求URL
     */
    @TableField("oper_url")
    private String operUrl;

    /**
     * 操作IP
     */
    @TableField("oper_ip")
    private String operIp;

    /**
     * 操作地点
     */
    @TableField("oper_location")
    private String operLocation;

    /**
     * 请求参数
     */
    @TableField("oper_param")
    private String operParam;

    /**
     * 返回结果
     */
    @TableField("json_result")
    private String jsonResult;

    /**
     * 结果：0-失败，1-成功
     */
    @TableField("status")
    private Short status;

    /**
     * 错误信息
     */
    @TableField("error_msg")
    private String errorMsg;

    /**
     * 操作时间
     */
    @TableField("oper_time")
    private LocalDateTime operTime;

    /**
     * 耗时（毫秒）
     */
    @TableField("cost_time")
    private Long costTime;
}
