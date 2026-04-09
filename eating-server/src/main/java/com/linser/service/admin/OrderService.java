package com.linser.service.admin;

import com.linser.dto.OrdersCancelDTO;
import com.linser.dto.OrdersConfirmDTO;
import com.linser.dto.OrdersPageQueryDTO;
import com.linser.dto.OrdersRejectionDTO;
import com.linser.entity.Orders;
import com.linser.result.PageResult;
import com.linser.vo.OrderStatisticsVO;

public interface OrderService {

    /**
     * 取消订单
     * @param ordersCancelDTO
     */
    void cancel(OrdersCancelDTO ordersCancelDTO);

    /**
     * 查询各个状态的订单数量统计
     * @return
     */
    OrderStatisticsVO statistics();

    /**
     * 完成订单
     * @param id
     */
    void complete(Long id);

    /**
     * 拒单
     * @param ordersRejectionDTO
     */
    void rejection(OrdersRejectionDTO ordersRejectionDTO);

    /**
     * 接单
     * @param ordersConfirmDTO
     */
    void confirm(OrdersConfirmDTO ordersConfirmDTO);

    /**
     * 查询订单详情
     * @param id
     * @return
     */
    Orders details(Long id);

    /**
     * 派送订单
     * @param id
     */
    void delivery(Long id);

    /**
     * 订单搜索（分页条件查询）
     * @param ordersPageQueryDTO
     * @return
     */
    PageResult conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO);
}
