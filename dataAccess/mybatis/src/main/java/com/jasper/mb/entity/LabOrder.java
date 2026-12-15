package com.jasper.mb.entity;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 知识点：订单 POJO。表名刻意取 {@code mb_order} 而不是 {@code order}（ORDER 是 SQL 关键字）。
 * 用于 {@code <collection>} 一对多、批量插入、Cursor 流式查询、RowBounds 逻辑分页等演示。
 */
@Data
public class LabOrder implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long userId;
    private String orderNo;
    private BigDecimal amount;
    /** 这里的 state_cd 是普通 String（PAID/CREATED/CLOSED），与 UserStatus 无关。 */
    private String stateCd;
    private LocalDateTime createdAt;
}
