package com.mall.charging.mapper;

import com.mall.charging.entity.BillingRule;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;

/**
 * 计费规则Mapper
 */
@Mapper
public interface BillingRuleMapper {
    /**
     * 插入计费规则
     */
    int insert(BillingRule rule);

    /**
     * 根据ID查询
     */
    BillingRule selectById(Long id);

    /**
     * 查询所有启用的规则
     */
    List<BillingRule> selectEnabledRules();

    /**
     * 根据规则类型查询启用的规则
     */
    List<BillingRule> selectEnabledRulesByType(String ruleType);

    /**
     * 更新规则
     */
    int update(BillingRule rule);

    /**
     * 删除规则
     */
    int deleteById(Long id);
}
