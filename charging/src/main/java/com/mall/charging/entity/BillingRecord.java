package com.mall.charging.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 计费记录实体
 */
@Data
public class BillingRecord {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 订单ID
     */
    private String orderId;

    /**
     * 计费类型（ORDER-订单计费, RECHARGE-充值, REFUND-退款）
     */
    private String billingType;

    /**
     * 计费金额
     */
    private BigDecimal amount;

    /**
     * 计费状态（SUCCESS-成功, FAILED-失败, PENDING-待处理）
     */
    private String status;

    /**
     * 计费描述
     */
    private String description;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
