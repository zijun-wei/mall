package com.mall.charging.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * 计费配置类（支持从Nacos配置中心动态刷新）
 */
@Data
@Configuration
@RefreshScope
@ConfigurationProperties(prefix = "billing")
public class BillingConfig {

    /**
     * 默认计费规则
     */
    private Default defaultConfig = new Default();

    /**
     * 金额限制
     */
    private Limits limits = new Limits();

    /**
     * 计费开关
     */
    private Boolean enabled = true;

    /**
     * 是否异步计费
     */
    private Boolean asyncEnabled = false;

    @Data
    public static class Default {
        /**
         * 订单默认费率
         */
        private BigDecimal orderRate = new BigDecimal("5.0");

        /**
         * 充值默认费率
         */
        private BigDecimal rechargeRate = BigDecimal.ZERO;

        /**
         * 退款默认费率
         */
        private BigDecimal refundRate = new BigDecimal("2.0");
    }

    @Data
    public static class Limits {
        /**
         * 最小金额
         */
        private BigDecimal minAmount = new BigDecimal("0.01");

        /**
         * 最大金额
         */
        private BigDecimal maxAmount = new BigDecimal("10000.00");
    }
}
