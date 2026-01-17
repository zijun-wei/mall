package com.mall.charging.service;

import com.mall.charging.entity.BillingRule;
import com.mall.charging.mapper.BillingRuleMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 计费规则服务
 */
@Slf4j
@Service
public class BillingRuleService {

    @Autowired
    private BillingRuleMapper billingRuleMapper;

    /**
     * 创建计费规则
     *
     * @param rule 计费规则
     * @return 创建的规则
     */
    @Transactional(rollbackFor = Exception.class)
    public BillingRule createRule(BillingRule rule) {
        billingRuleMapper.insert(rule);
        log.info("创建计费规则成功，ruleId: {}, ruleName: {}", rule.getId(), rule.getRuleName());
        return rule;
    }

    /**
     * 更新计费规则
     *
     * @param rule 计费规则
     * @return 更新后的规则
     */
    @Transactional(rollbackFor = Exception.class)
    public BillingRule updateRule(BillingRule rule) {
        billingRuleMapper.update(rule);
        log.info("更新计费规则成功，ruleId: {}", rule.getId());
        return rule;
    }

    /**
     * 删除计费规则
     *
     * @param id 规则ID
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteRule(Long id) {
        billingRuleMapper.deleteById(id);
        log.info("删除计费规则成功，ruleId: {}", id);
    }

    /**
     * 查询所有启用的规则
     *
     * @return 规则列表
     */
    public List<BillingRule> getEnabledRules() {
        return billingRuleMapper.selectEnabledRules();
    }

    /**
     * 根据类型查询启用的规则
     *
     * @param ruleType 规则类型
     * @return 规则列表
     */
    public List<BillingRule> getEnabledRulesByType(String ruleType) {
        return billingRuleMapper.selectEnabledRulesByType(ruleType);
    }

    /**
     * 根据ID查询规则
     *
     * @param id 规则ID
     * @return 规则
     */
    public BillingRule getRuleById(Long id) {
        return billingRuleMapper.selectById(id);
    }
}
