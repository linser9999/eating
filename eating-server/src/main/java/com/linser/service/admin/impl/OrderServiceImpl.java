package com.linser.service.admin.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.linser.Mapper.OrderDetailMapper;
import com.linser.Mapper.OrdersMapper;
import com.linser.dto.OrdersCancelDTO;
import com.linser.dto.OrdersConfirmDTO;
import com.linser.dto.OrdersPageQueryDTO;
import com.linser.dto.OrdersRejectionDTO;
import com.linser.entity.OrderDetail;
import com.linser.entity.Orders;
import com.linser.exception.OrderBusinessException;
import com.linser.result.PageResult;
import com.linser.service.admin.OrderService;
import com.linser.vo.OrderStatisticsVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrdersMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    /**
     * 取消订单
     * @param ordersCancelDTO
     */
    @Override
    @Transactional
    public void cancel(OrdersCancelDTO ordersCancelDTO) {
        Orders orders = orderMapper.getById(ordersCancelDTO.getId());

        if (orders == null) {
            throw new OrderBusinessException("订单不存在");
        }

        // 检查订单状态，只有待接单状态的订单才能取消
        if (!orders.TO_BE_CONFIRMED.equals(orders.getStatus())) {
            throw new OrderBusinessException("订单状态不正确，无法取消");
        }

        // 更新订单状态为已取消
        Orders updateOrder = Orders.builder()
                .id(ordersCancelDTO.getId())
                .status(orders.CANCELLED)
                .cancelReason(ordersCancelDTO.getCancelReason())
                .cancelTime(LocalDateTime.now())
                .build();

        orderMapper.update(updateOrder);
    }

    /**
     * 查询各个状态的订单数量统计
     * @return
     */
    @Override
    public OrderStatisticsVO statistics() {
        OrderStatisticsVO orderStatisticsVO = new OrderStatisticsVO();

        // 查询待接单数量（状态 2）
        Integer toBeConfirmed = orderMapper.countByStatus(Orders.TO_BE_CONFIRMED);

        // 查询已接单/待派送数量（状态 3）
        Integer confirmed = orderMapper.countByStatus(Orders.CONFIRMED);

        // 查询派送中数量（状态 4）
        Integer deliveryInProgress = orderMapper.countByStatus(Orders.DELIVERY_IN_PROGRESS);

        orderStatisticsVO.setToBeConfirmed(toBeConfirmed);
        orderStatisticsVO.setConfirmed(confirmed);
        orderStatisticsVO.setDeliveryInProgress(deliveryInProgress);

        return orderStatisticsVO;
    }

    /**
     * 完成订单
     * @param id
     */
    @Override
    @Transactional
    public void complete(Long id) {
        Orders orders = orderMapper.getById(id);

        if (orders == null) {
            throw new OrderBusinessException("订单不存在");
        }

        // 检查订单状态，只有派送中的订单才能完成
        if (!Orders.DELIVERY_IN_PROGRESS.equals(orders.getStatus())) {
            throw new OrderBusinessException("订单状态不正确，无法完成");
        }

        // 更新订单状态为已完成
        Orders updateOrder = Orders.builder()
                .id(id)
                .status(Orders.COMPLETED)
                .deliveryTime(LocalDateTime.now())
                .build();

        orderMapper.update(updateOrder);
    }

    /**
     * 拒单
     * @param ordersRejectionDTO
     */
    @Override
    @Transactional
    public void rejection(OrdersRejectionDTO ordersRejectionDTO) {
        Orders orders = orderMapper.getById(ordersRejectionDTO.getId());

        if (orders == null) {
            throw new OrderBusinessException("订单不存在");
        }

        // 检查订单状态，只有待接单状态的订单才能拒单
        if (!Orders.TO_BE_CONFIRMED.equals(orders.getStatus())) {
            throw new OrderBusinessException("订单状态不正确，无法拒单");
        }

        // 更新订单状态为已取消，并记录拒单原因
        Orders updateOrder = Orders.builder()
                .id(ordersRejectionDTO.getId())
                .status(Orders.CANCELLED)
                .rejectionReason(ordersRejectionDTO.getRejectionReason())
                .cancelTime(LocalDateTime.now())
                .build();

        orderMapper.update(updateOrder);
    }

    /**
     * 接单
     * @param ordersConfirmDTO
     */
    @Override
    @Transactional
    public void confirm(OrdersConfirmDTO ordersConfirmDTO) {
        Orders orders = orderMapper.getById(ordersConfirmDTO.getId());

        if (orders == null) {
            throw new OrderBusinessException("订单不存在");
        }

        // 检查订单状态，只有待接单状态的订单才能接单
        if (!Orders.TO_BE_CONFIRMED.equals(orders.getStatus())) {
            throw new OrderBusinessException("订单状态不正确，无法接单");
        }

        // 更新订单状态为已接单
        Orders updateOrder = Orders.builder()
                .id(ordersConfirmDTO.getId())
                .status(Orders.CONFIRMED)
                .checkoutTime(LocalDateTime.now())
                .build();

        orderMapper.update(updateOrder);
    }

    /**
     * 查询订单详情
     * @param id
     * @return
     */
    @Override
    public Orders details(Long id) {
        // 查询订单基本信息
        Orders orders = orderMapper.getById(id);

        if (orders == null) {
            throw new OrderBusinessException("订单不存在");
        }

        // 查询订单明细
        List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(id);

        // 将订单明细设置到订单对象中
        orders.setOrderDetailList(orderDetailList);

        return orders;
    }

    /**
     * 派送订单
     * @param id
     */
    @Override
    @Transactional
    public void delivery(Long id) {
        Orders orders = orderMapper.getById(id);

        if (orders == null) {
            throw new OrderBusinessException("订单不存在");
        }

        // 检查订单状态，只有已接单的订单才能派送
        if (!Orders.CONFIRMED.equals(orders.getStatus())) {
            throw new OrderBusinessException("订单状态不正确，无法派送");
        }

        // 更新订单状态为派送中
        Orders updateOrder = Orders.builder()
                .id(id)
                .status(Orders.DELIVERY_IN_PROGRESS)
                .deliveryTime(LocalDateTime.now())
                .build();

        orderMapper.update(updateOrder);
    }

    /**
     * 订单搜索（分页条件查询）
     * @param ordersPageQueryDTO
     * @return
     */
    @Override
    public PageResult conditionSearch(OrdersPageQueryDTO ordersPageQueryDTO) {
        // 开启分页
        PageHelper.startPage(ordersPageQueryDTO.getPage(), ordersPageQueryDTO.getPageSize());

        // 查询订单列表
        Page<Orders> page = orderMapper.pageQuery2(ordersPageQueryDTO);

        // 获取总记录数
        long total = page.getTotal();

        // 获取订单列表数据
        List<Orders> records = page.getResult();

        // 为每个订单查询订单明细
        for (Orders orders : records) {
            List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(orders.getId());
            orders.setOrderDetailList(orderDetailList);
        }

        return new PageResult(total, records);
    }
}
