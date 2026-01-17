package com.mall.charging.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 计费规则实体
 */
@Data
public class BillingRule {
    /**
     * 主键ID
     */
    private Long id;

    /**
     * 规则名称
     */
    private String ruleName;

    /**
     * 规则类型（FIXED-固定金额, PERCENTAGE-百分比, TIERED-阶梯计费）
     */
    private String ruleType;

    /**
     * 计费值（固定金额或百分比）
     */
    private BigDecimal ruleValue;

    /**
     * 最小金额
     */
    private BigDecimal minAmount;

    /**
     * 最大金额
     */
    private BigDecimal maxAmount;

    /**
     * 是否启用（1-启用, 0-禁用）
     */
    private Integer enabled;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}
