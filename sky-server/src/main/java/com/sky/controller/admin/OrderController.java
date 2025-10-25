package com.sky.controller.admin;


import com.sky.dto.*;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.OrderService;
import com.sky.vo.OrderVO;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@RequestMapping("/admin/order")
@Api(tags = "订单接口")
@Slf4j
@RestController("adminOrderController")
public class OrderController {

    @Autowired
    private OrderService orderService;




    /**
     * 条件搜索订单
     */
    @GetMapping("/conditionSearch")
    public Result<PageResult> conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO) {
        return Result.success(orderService.conditionSearch(ordersPageQueryDTO));

    }

    /**
     * 各个状态的订单数量统计
     */
    @GetMapping("/statistics")
    public Result statistics() {
        return Result.success(orderService.statistics());
    }


    /**
     * 订单确认
     */
    @PutMapping ("/confirm")
    public Result confirm(@RequestBody OrdersConfirmDTO  ordersConfirmDTO) {
        orderService.confirm(ordersConfirmDTO);
        return Result.success();
    }

    /**
     * 订单取消
     */
    @PutMapping("/cancel")
    public Result cancel(@RequestBody OrdersCancelDTO ordersCancelDTO) throws Exception {
        orderService.admincancel(ordersCancelDTO);
        return Result.success();
    }

    /**
     * 订单拒绝
     */
    @PutMapping("/rejection")
    public Result rejection(@RequestBody OrdersRejectionDTO ordersRejectionDTO) throws Exception {
        orderService.rejection(ordersRejectionDTO);
        return Result.success();
    }

    /**
     * 订单派送
     */
    @PutMapping("/delivery/{id}")
    public Result delivery( @PathVariable("id") Long id) {

        orderService.delivery(id);
        return Result.success();
    }

    /**
     * 订单完成
     */
    @PutMapping("/complete/{id}")
    public Result complete( @PathVariable("id") Long id) {
        orderService.complete(id);
        return Result.success();
    }

    /**
     * 订单详情
     *
     * @param id
     * @return
     */
    @GetMapping("/details/{id}")
    public Result<OrderVO> details(@PathVariable("id") Long id) {
        return Result.success(orderService.orderDetail(id));
    }

}
