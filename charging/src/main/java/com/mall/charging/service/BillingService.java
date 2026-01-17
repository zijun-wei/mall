package com.mall.charging.service;

import com.mall.charging.entity.BillingRecord;
import com.mall.charging.entity.BillingRule;
import com.mall.charging.mapper.BillingRecordMapper;
import com.mall.charging.mapper.BillingRuleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 计费服务
 */
@Slf4j
@Service
public class BillingService {

    @Autowired
    private BillingRecordMapper billingRecordMapper;

    @Autowired
    private BillingRuleMapper billingRuleMapper;

    /**
     * 执行计费
     *
     * @param userId      用户ID
     * @param orderId     订单ID
     * @param baseAmount  基础金额
     * @param billingType 计费类型
     * @return 计费记录
     */
    @Transactional(rollbackFor = Exception.class)
    public BillingRecord executeBilling(Long userId, String orderId, BigDecimal baseAmount, String billingType) {
        log.info("开始计费，userId: {}, orderId: {}, baseAmount: {}, billingType: {}", 
                userId, orderId, baseAmount, billingType);

        // 检查是否已存在该订单的计费记录
        BillingRecord existingRecord = billingRecordMapper.selectByOrderId(orderId);
        if (existingRecord != null) {
            log.warn("订单已存在计费记录，orderId: {}", orderId);
            return existingRecord;
        }

        // 计算实际计费金额
        BigDecimal actualAmount = calculateBillingAmount(baseAmount, billingType);

        // 创建计费记录
        BillingRecord record = new BillingRecord();
        record.setUserId(userId);
        record.setOrderId(orderId);
        record.setBillingType(billingType);
        record.setAmount(actualAmount);
        record.setStatus("SUCCESS");
        record.setDescription(String.format("订单计费，基础金额: %s, 实际金额: %s", baseAmount, actualAmount));

        billingRecordMapper.insert(record);
        log.info("计费完成，recordId: {}, actualAmount: {}", record.getId(), actualAmount);

        return record;
    }

    /**
     * 计算计费金额
     *
     * @param baseAmount  基础金额
     * @param billingType 计费类型
     * @return 实际计费金额
     */
    private BigDecimal calculateBillingAmount(BigDecimal baseAmount, String billingType) {
        // 获取启用的计费规则
        List<BillingRule> rules = billingRuleMapper.selectEnabledRulesByType(billingType);

        if (rules.isEmpty()) {
            // 如果没有规则，直接返回基础金额
            return baseAmount;
        }

        BigDecimal result = baseAmount;

        // 应用所有启用的规则
        for (BillingRule rule : rules) {
            result = applyRule(result, rule);
        }

        return result.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 应用单个计费规则
     *
     * @param amount 当前金额
     * @param rule   计费规则
     * @return 应用规则后的金额
     */
    private BigDecimal applyRule(BigDecimal amount, BillingRule rule) {
        BigDecimal result = amount;

        switch (rule.getRuleType()) {
            case "FIXED":
                // 固定金额：直接加上或减去固定值
                result = amount.add(rule.getRuleValue());
                break;
            case "PERCENTAGE":
                // 百分比：按百分比计算
                BigDecimal percentage = rule.getRuleValue().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP);
                result = amount.multiply(percentage);
                break;
            case "TIERED":
                // 阶梯计费：根据金额区间计算
                result = calculateTieredAmount(amount, rule);
                break;
            default:
                log.warn("未知的计费规则类型: {}", rule.getRuleType());
                break;
        }

        // 应用最小和最大金额限制
        if (rule.getMinAmount() != null && result.compareTo(rule.getMinAmount()) < 0) {
            result = rule.getMinAmount();
        }
        if (rule.getMaxAmount() != null && result.compareTo(rule.getMaxAmount()) > 0) {
            result = rule.getMaxAmount();
        }

        return result;
    }

    /**
     * 计算阶梯计费金额
     *
     * @param amount 基础金额
     * @param rule   规则
     * @return 计费金额
     */
    private BigDecimal calculateTieredAmount(BigDecimal amount, BillingRule rule) {
        // 简化版阶梯计费：根据金额区间应用不同费率
        // 实际应用中可以根据具体业务需求实现更复杂的阶梯逻辑
        if (rule.getMinAmount() != null && amount.compareTo(rule.getMinAmount()) < 0) {
            return amount.multiply(rule.getRuleValue().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
        }
        return amount.multiply(rule.getRuleValue().divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
    }

    /**
     * 查询用户计费记录
     *
     * @param userId 用户ID
     * @return 计费记录列表
     */
    public List<BillingRecord> getBillingRecordsByUserId(Long userId) {
        return billingRecordMapper.selectByUserId(userId);
    }

    /**
     * 查询用户总消费金额
     *
     * @param userId 用户ID
     * @return 总消费金额
     */
    public BigDecimal getTotalAmountByUserId(Long userId) {
        BigDecimal total = billingRecordMapper.selectTotalAmountByUserId(userId);
        return total != null ? total : BigDecimal.ZERO;
    }

    /**
     * 根据订单ID查询计费记录
     *
     * @param orderId 订单ID
     * @return 计费记录
     */
    public BillingRecord getBillingRecordByOrderId(String orderId) {
        return billingRecordMapper.selectByOrderId(orderId);
    }
}
