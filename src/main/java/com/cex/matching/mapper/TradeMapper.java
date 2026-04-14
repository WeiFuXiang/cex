package com.cex.matching.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cex.matching.entity.TradeDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 成交记录 Mapper
 */
@Mapper
public interface TradeMapper extends BaseMapper<TradeDO> {
}
