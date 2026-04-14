package com.cex.matching.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cex.matching.entity.Order;
import com.cex.matching.entity.OrderDO;
import com.cex.matching.entity.OrderSide;
import com.cex.matching.entity.OrderStatus;
import com.cex.matching.entity.OrderType;
import com.cex.matching.entity.Trade;
import com.cex.matching.entity.TradeDO;
import com.cex.matching.mapper.OrderMapper;
import com.cex.matching.mapper.TradeMapper;
import jakarta.annotation.Resource;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单持久化服务
 */
@Service
public class OrderPersistenceService {

    @Resource
    private OrderMapper orderMapper;

    @Resource
    private TradeMapper tradeMapper;

    /**
     * 保存订单到数据库
     */
    public void saveOrder(Order order) {
        OrderDO orderDO = convertToDO(order);
        orderDO.setCreatedAt(LocalDateTime.now());
        orderDO.setUpdatedAt(LocalDateTime.now());
        orderMapper.insert(orderDO);
    }

    /**
     * 更新订单状态
     */
    public void updateOrder(Order order) {
        OrderDO orderDO = convertToDO(order);
        orderMapper.updateById(orderDO);
    }

    /**
     * 保存成交记录
     */
    public void saveTrade(Trade trade) {
        TradeDO tradeDO = new TradeDO();
        tradeDO.setTradeId("TRD_" + System.nanoTime());
        tradeDO.setSymbol(trade.getSymbol());
        tradeDO.setTakerOrderId(trade.getTakerOrderId());
        tradeDO.setTakerUserId(trade.getTakerUserId());
        tradeDO.setMakerOrderId(trade.getMakerOrderId());
        tradeDO.setMakerUserId(trade.getMakerUserId());
        tradeDO.setPrice(trade.getPrice());
        tradeDO.setQuantity(trade.getQuantity());
        tradeDO.setAmount(trade.getPrice().multiply(trade.getQuantity()));
        tradeDO.setCreatedAt(LocalDateTime.now());
        tradeMapper.insert(tradeDO);
    }

    /**
     * 查询用户订单
     */
    public List<OrderDO> getUserOrders(String userId, String symbol) {
        LambdaQueryWrapper<OrderDO> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderDO::getUserId, userId);
        if (symbol != null) {
            wrapper.eq(OrderDO::getSymbol, symbol);
        }
        wrapper.orderByDesc(OrderDO::getCreatedAt);
        return orderMapper.selectList(wrapper);
    }

    /**
     * 查询订单
     */
    public OrderDO getOrder(String orderId) {
        return orderMapper.selectById(orderId);
    }

    /**
     * 查询成交历史
     */
    public List<TradeDO> getTradeHistory(String symbol, int limit) {
        LambdaQueryWrapper<TradeDO> wrapper = new LambdaQueryWrapper<>();
        if (symbol != null) {
            wrapper.eq(TradeDO::getSymbol, symbol);
        }
        wrapper.orderByDesc(TradeDO::getCreatedAt);
        wrapper.last("LIMIT " + limit);
        return tradeMapper.selectList(wrapper);
    }

    private OrderDO convertToDO(Order order) {
        OrderDO orderDO = new OrderDO();
        BeanUtils.copyProperties(order, orderDO);
        orderDO.setSide(order.getSide().name());
        orderDO.setType(order.getType().name());
        orderDO.setStatus(order.getStatus().name());
        return orderDO;
    }
}
