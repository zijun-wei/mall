package com.mall.charging.mapper;

import com.mall.charging.entity.BillingRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 计费记录Mapper
 */
@Mapper
public interface BillingRecordMapper {
    /**
     * 插入计费记录
     */
    int insert(BillingRecord record);

    /**
     * 根据ID查询
     */
    BillingRecord selectById(Long id);

    /**
     * 根据订单ID查询
     */
    BillingRecord selectByOrderId(String orderId);

    /**
     * 根据用户ID查询计费记录列表
     */
    List<BillingRecord> selectByUserId(@Param("userId") Long userId);

    /**
     * 更新计费记录状态
     */
    int updateStatus(@Param("id") Long id, @Param("status") String status);

    /**
     * 查询用户总消费金额
     */
    java.math.BigDecimal selectTotalAmountByUserId(@Param("userId") Long userId);
}
