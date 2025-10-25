package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {

    /**
     * 插入订单数据
     * @param orders
     */
//    @Insert("insert into orders (id, number, status, pay_method, create_time, pay_time, update_time, check_out_time, amount, tableware_id, address_book_id, user_id) values (#{id}, #{number}, #{status}, #{payMethod}, #{createTime}, #{payTime}, #{updateTime}, #{checkOutTime}, #{amount}, #{tablewareId}, #{addressBookId},#{userId})")

    void insert (Orders orders);

    /**
     * 根据订单号查询订单
     * @param orderNumber
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 修改订单信息
     * @param orders
     */
    void update(Orders orders);


    /**
     * 订单分页查询
     * @param ordersPageQueryDTO
     * @return
     */
    Page<Orders> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 根据id查询订单
     * @param id
     * @return
     */
    @Select("select * from orders where id = #{id}")
    Orders getById(Long id);


    /**
     * 根据状态统计订单数量
     * @param
     * @return
     */
    @Select("select count(id) from orders where status = #{status}")
    Integer countStatus(Integer toBeConfirmed);


    /**
     * 获取订单状态数量
     * @param status
     * @return
     */
    @Select("select * from orders where status = #{status} and order_time < #{orderTime}")
    List<Orders> getByStatusAndOrderTime(Integer status, String orderTime);


    /**
     * 根据状态统计订单金额总量
     * @param map
     * @return
     */
    Double sumByMap(Map map);

    /**
     *
     * @param map
     * @return
     */
    Integer countByMap(Map map);
}
