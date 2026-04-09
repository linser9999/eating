package com.linser.Mapper;

import com.github.pagehelper.Page;
import com.linser.dto.HistoryOrdersPageQueryDTO;
import com.linser.dto.OrdersPageQueryDTO;
import com.linser.entity.Orders;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrdersMapper {

    /**
     * 插入订单
     * @param orders
     */
    void insert(Orders orders);

    /**
     * 根据 id 查询订单
     * @param id
     * @return
     */
    @Select("select * from orders where id = #{id}")
    Orders getById(Long id);

    /**
     * 根据订单号查询订单
     * @param orderNumber
     * @return
     */
    @Select("select * from orders where number = #{orderNumber}")
    Orders getByOrderNumber(String orderNumber);

    /**
     * 更新订单信息
     * @param orders
     */
    void update(Orders orders);

    /**
     * 分页查询历史订单
     * @param historyOrdersPageQueryDTO
     * @return
     */
    List<Orders> pageQuery(HistoryOrdersPageQueryDTO historyOrdersPageQueryDTO);

    /**
     * 根据用户 id 和订单状态查询订单数量
     * @param userId
     * @param status
     * @return
     */
    // Integer countByUserIdAndStatus(Long userId, Integer status);

    /**
     * 取消订单
     * @param orders
     */
    void cancel(Orders orders);

    /**
     * 拒单
     * @param orders
     */
    void rejection(Orders orders);

    /**
     * 根据id查询
     * @param id
     * @return
     */
    Orders selectById(Long id);


    /**
     * 分页条件查询订单
     * @param ordersPageQueryDTO
     * @return
     */
    Page<Orders> pageQuery2(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 根据订单状态统计订单数量
     * @param status
     * @return
     */
    Integer countByStatus(Integer status);

    /**
     * 根据状态和下单时间查询订单
     * @param status
     * @param orderTime
     */
    @Select("select * from orders where status = #{status} and order_time < #{orderTime}")
    List<Orders> getByStatusAndOrdertimeLT(Integer status, LocalDateTime orderTime);



    /**
     * 分页条件查询订单（管理端）
     * @param ordersPageQueryDTO
     * @return
     */
    // List<Orders> pageQueryForAdmin(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 根据 Map 条件统计营业额
     * @param map
     * @return
     */
    Double sumByMap(Map<String, Object> map);

    /**
     * 统计所有订单数量
     * @return
     */
    Integer countAll();

    /**
     * 根据时间范围统计订单数量
     * @param beginTime
     * @param endTime
     * @return
     */
    Integer countByTimeRange(LocalDateTime beginTime, LocalDateTime endTime);

    /**
     * 根据 Map 条件统计订单数量
     * @param map
     * @return
     */
    Integer countByMap(Map<String, Object> map);
}
