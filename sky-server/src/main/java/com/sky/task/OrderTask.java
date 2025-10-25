package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Slf4j
public class OrderTask {

    @Autowired
    OrderMapper orderMapper;


    /**
     * 每分钟检查一次
     */
    @Scheduled(cron = "0 * * * * ? *")
    public  void processOutTimeOrder(){
        log.info("处理超时订单", LocalDateTime.now());

        List<Orders> byStatusAndOrderTime = orderMapper.getByStatusAndOrderTime(Orders.PAID, String.valueOf(LocalDateTime.now().plusMinutes(-15)));

        if (byStatusAndOrderTime != null && byStatusAndOrderTime.size() > 0){
            for (Orders orders : byStatusAndOrderTime) {
                orders.setStatus(Orders.CANCELLED);
                orders.setCancelReason("支付超时");
                orders.setCancelTime(LocalDateTime.now());
                orderMapper.update(orders);
            }
        }

    }


    /**
     * 处理派送中订单
     */
    @Scheduled(cron = "0 0 1 * * ? *")
    public void processDeliveryTimeOrder(){
        log.info("处理派送中订单", LocalDateTime.now());

        List<Orders> byStatusAndOrderTime = orderMapper.getByStatusAndOrderTime(Orders.DELIVERY_IN_PROGRESS, String.valueOf(LocalDateTime.now().plusMinutes(-60)));

        if (byStatusAndOrderTime != null && byStatusAndOrderTime.size() > 0){
            for (Orders orders : byStatusAndOrderTime) {
                orders.setStatus(Orders.COMPLETED);
            }
        }
    }


}
