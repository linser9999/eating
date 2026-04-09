package com.linser.service.user;

import com.linser.dto.OrdersSubmitDTO;
import com.linser.entity.Orders;
import com.linser.result.PageResult;
import com.linser.vo.OrderSubmitVO;

import java.util.Map;

public interface OrderService {

    /**
     * 用户下单
     * @param ordersSubmitDTO
     * @return
     */
    OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO);

    /**
     * 订单支付
     * @param orderNumber
     * @param payMethod
     */
    void payment(String orderNumber, Integer payMethod);

    /**
     * 查询订单详情
     * @param id
     * @return
     */
    Orders getOrderDetail(Long id);

    /**
     * 取消订单
     * @param id
     */
    void cancel(Long id);

    /**
     * 催单
     * @param id
     */
    void reminder(Long id);

    /**
     * 再来一单
     * @param id
     */
    void repetition(Long id);

    /**
     * 查询历史订单
     * @param page
     * @param pageSize
     * @param status
     * @return
     */
    PageResult getHistoryOrders(Integer page, Integer pageSize, Integer status);
}
