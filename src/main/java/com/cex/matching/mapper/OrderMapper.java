package com.cex.matching.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cex.matching.entity.OrderDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单 Mapper
 */
@Mapper
public interface OrderMapper extends BaseMapper<OrderDO> {
}
