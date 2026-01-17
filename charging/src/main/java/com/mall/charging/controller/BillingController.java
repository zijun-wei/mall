package com.mall.charging.controller;

import com.mall.charging.entity.BillingRecord;
import com.mall.charging.entity.BillingRule;
import com.mall.charging.service.BillingService;
import com.mall.charging.service.BillingRuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 计费控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/billing")
public class BillingController {

    @Autowired
    private BillingService billingService;

    @Autowired
    private BillingRuleService billingRuleService;

    /**
     * 执行计费
     *
     * @param request 计费请求
     * @return 计费结果
     */
    @PostMapping("/execute")
    public Map<String, Object> executeBilling(@RequestBody BillingRequest request) {
        Map<String, Object> result = new HashMap<>();
        try {
            BillingRecord record = billingService.executeBilling(
                    request.getUserId(),
                    request.getOrderId(),
                    request.getBaseAmount(),
                    request.getBillingType()
            );
            result.put("success", true);
            result.put("data", record);
            result.put("message", "计费成功");
        } catch (Exception e) {
            log.error("计费失败", e);
            result.put("success", false);
            result.put("message", "计费失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 查询用户计费记录
     *
     * @param userId 用户ID
     * @return 计费记录列表
     */
    @GetMapping("/records/{userId}")
    public Map<String, Object> getBillingRecords(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            List<BillingRecord> records = billingService.getBillingRecordsByUserId(userId);
            result.put("success", true);
            result.put("data", records);
        } catch (Exception e) {
            log.error("查询计费记录失败", e);
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 查询用户总消费金额
     *
     * @param userId 用户ID
     * @return 总消费金额
     */
    @GetMapping("/total/{userId}")
    public Map<String, Object> getTotalAmount(@PathVariable Long userId) {
        Map<String, Object> result = new HashMap<>();
        try {
            BigDecimal total = billingService.getTotalAmountByUserId(userId);
            result.put("success", true);
            result.put("data", total);
        } catch (Exception e) {
            log.error("查询总消费金额失败", e);
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 根据订单ID查询计费记录
     *
     * @param orderId 订单ID
     * @return 计费记录
     */
    @GetMapping("/order/{orderId}")
    public Map<String, Object> getBillingRecordByOrderId(@PathVariable String orderId) {
        Map<String, Object> result = new HashMap<>();
        try {
            BillingRecord record = billingService.getBillingRecordByOrderId(orderId);
            result.put("success", true);
            result.put("data", record);
        } catch (Exception e) {
            log.error("查询计费记录失败", e);
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 创建计费规则
     *
     * @param rule 计费规则
     * @return 创建结果
     */
    @PostMapping("/rule")
    public Map<String, Object> createRule(@RequestBody BillingRule rule) {
        Map<String, Object> result = new HashMap<>();
        try {
            BillingRule createdRule = billingRuleService.createRule(rule);
            result.put("success", true);
            result.put("data", createdRule);
            result.put("message", "创建规则成功");
        } catch (Exception e) {
            log.error("创建计费规则失败", e);
            result.put("success", false);
            result.put("message", "创建失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 查询所有启用的规则
     *
     * @return 规则列表
     */
    @GetMapping("/rules")
    public Map<String, Object> getEnabledRules() {
        Map<String, Object> result = new HashMap<>();
        try {
            List<BillingRule> rules = billingRuleService.getEnabledRules();
            result.put("success", true);
            result.put("data", rules);
        } catch (Exception e) {
            log.error("查询计费规则失败", e);
            result.put("success", false);
            result.put("message", "查询失败: " + e.getMessage());
        }
        return result;
    }

    /**
     * 计费请求对象
     */
    public static class BillingRequest {
        private Long userId;
        private String orderId;
        private BigDecimal baseAmount;
        private String billingType;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public String getOrderId() {
            return orderId;
        }

        public void setOrderId(String orderId) {
            this.orderId = orderId;
        }

        public BigDecimal getBaseAmount() {
            return baseAmount;
        }

        public void setBaseAmount(BigDecimal baseAmount) {
            this.baseAmount = baseAmount;
        }

        public String getBillingType() {
            return billingType;
        }

        public void setBillingType(String billingType) {
            this.billingType = billingType;
        }
    }
}
