package com.linser.service.user.impl;

import cn.hutool.json.JSONUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.linser.Mapper.AddressBookMapper;
import com.linser.Mapper.OrderDetailMapper;
import com.linser.Mapper.OrdersMapper;
import com.linser.Mapper.ShoppingCartMapper;
import com.linser.context.BaseContext;
import com.linser.context.MessageConstant;
import com.linser.context.RedisConstant;
import com.linser.dto.OrdersSubmitDTO;
import com.linser.entity.*;
import com.linser.exception.AddressBookBusinessException;
import com.linser.exception.OrderBusinessException;
import com.linser.properties.WeChatProperties;
import com.linser.result.PageResult;
import com.linser.service.user.OrderService;
import com.linser.vo.OrderSubmitVO;
import com.linser.websocket.WebSocketServer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service("userOrderServiceImpl")
@Slf4j
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private AddressBookMapper addressBookMapper;

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;

    @Autowired
    private WeChatProperties weChatProperties;

    // @Autowired
    // private WeChatPayUtil weChatPayUtil;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private WebSocketServer webSocketServer;

    /**
     * 用户下单
     * @param ordersSubmitDTO
     * @return
     */
    @Override
    @Transactional
    public OrderSubmitVO submit(OrdersSubmitDTO ordersSubmitDTO) {
        // 获取当前用户 ID
        Long userId = BaseContext.getCurrentId();

        // 1. 查询地址信息
        AddressBook addressBook = addressBookMapper.getById(ordersSubmitDTO.getAddressBookId());
        if (addressBook == null) {
            throw new AddressBookBusinessException(MessageConstant.ADDRESS_BOOK_NOT_FOUND);
        }

        // 2. 查询购物车商品
        List<ShoppingCart> shoppingCartList = shoppingCartMapper.list(userId);
        if (shoppingCartList == null || shoppingCartList.isEmpty()) {
            throw new OrderBusinessException(MessageConstant.SHOPPING_CART_IS_NULL);
        }

        // 3. 生成订单号
        String orderNumber = generateOrderNumber();

        // 4. 构建订单对象
        Orders orders = Orders.builder()
                .number(orderNumber)
                .status(Orders.PENDING_PAYMENT)
                .userId(userId)
                .addressBookId(ordersSubmitDTO.getAddressBookId())
                .orderTime(LocalDateTime.now())
                .payMethod(ordersSubmitDTO.getPayMethod())
                .payStatus(Orders.UN_PAID)
                .amount(ordersSubmitDTO.getAmount())
                .remark(ordersSubmitDTO.getRemark())
                .phone(addressBook.getPhone())
                .address(addressBook.getProvinceName() + addressBook.getCityName() +
                        addressBook.getDistrictName() + addressBook.getDetail())
                .userName(addressBook.getConsignee())
                .consignee(addressBook.getConsignee())
                .estimatedDeliveryTime(ordersSubmitDTO.getEstimatedDeliveryTime())
                .deliveryStatus(ordersSubmitDTO.getDeliveryStatus())
                .packAmount(ordersSubmitDTO.getPackAmount())
                .tablewareNumber(ordersSubmitDTO.getTablewareNumber())
                .tablewareStatus(ordersSubmitDTO.getTablewareStatus())
                .build();

        // 5. 插入订单
        ordersMapper.insert(orders);

        // 6. 批量插入订单明细
        List<OrderDetail> orderDetailList = shoppingCartList.stream().map(cart -> {
            return OrderDetail.builder()
                    .orderId(orders.getId())
                    .name(cart.getName())
                    .image(cart.getImage())
                    .dishId(cart.getDishId())
                    .setmealId(cart.getSetmealId())
                    .dishFlavor(cart.getDishFlavor())
                    .number(cart.getNumber())
                    .amount(cart.getAmount())
                    .build();
        }).collect(Collectors.toList());

        orderDetailMapper.insertBatch(orderDetailList);

        // 7. 清空购物车
        shoppingCartMapper.deleteByUserId(userId);

        // 8. 返回 VO
        return OrderSubmitVO.builder()
                .id(orders.getId())
                .orderNumber(orderNumber)
                .orderAmount(orders.getAmount())
                .orderTime(orders.getOrderTime())
                .build();
    }

    /**
     * 订单支付
     * @param orderNumber
     * @param payMethod
     */
    @Override
    @Transactional
    public void payment(String orderNumber, Integer payMethod) {
        // 1. 查询订单
        Orders orders = ordersMapper.getByOrderNumber(orderNumber);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        // 2. 调用微信支付接口（这里简化处理）
        // 实际项目中需要调用微信支付 API

        // 3. 更新订单状态
        orders.setPayMethod(payMethod);
        orders.setPayStatus(Orders.PAID);
        orders.setStatus(Orders.TO_BE_CONFIRMED);
        orders.setCheckoutTime(LocalDateTime.now());

        ordersMapper.update(orders);

        // 像前端推送消息
        HashMap<String, Object> map = new HashMap<>();
        map.put("type", 1); // 1表示来单提醒  2表示客户催单
        map.put("orderId", orders.getUserId());
        map.put("content", "订单号：" + orders.getNumber());

        webSocketServer.sendToAllClient(JSONUtil.toJsonStr(map));

        // 4. 清理 Redis 中的超时订单（如果有）
        String key = RedisConstant.ORDER_TIMEOUT + orderNumber;
        stringRedisTemplate.delete(key);
    }

    /**
     * 查询订单详情
     * @param id
     * @return
     */
    @Override
    public Orders getOrderDetail(Long id) {

        // 2. 查询订单明细
        Orders orders = ordersMapper.selectById(id);

        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        return orders;
    }

    /**
     * 取消订单
     * @param id
     */
    @Override
    @Transactional
    public void cancel(Long id) {
        // 1. 查询订单
        Orders orders = ordersMapper.getById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        // 2. 检查订单状态（只有待付款和待接单可以取消）
        if (orders.getStatus() != Orders.PENDING_PAYMENT && orders.getStatus() != Orders.TO_BE_CONFIRMED) {
            throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        }

        // 3. 如果是已付款订单，需要调用退款接口（这里简化处理）
        if (orders.getPayStatus() == Orders.PAID) {
            // 调用微信退款 API
            refundWeChatOrder(orders.getNumber());
        }

        // 4. 取消订单
        orders.setCancelTime(LocalDateTime.now());
        ordersMapper.cancel(orders);
    }

    /**
     * 催单
     * @param id
     */
    @Override
    public void reminder(Long id) {
        // 1. 查询订单
        Orders orders = ordersMapper.getById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        // 2. 检查订单状态（只有派送中可以催单）
        // if (orders.getStatus() != Orders.DELIVERY_IN_PROGRESS) {
        //     throw new OrderBusinessException(MessageConstant.ORDER_STATUS_ERROR);
        // }

        // 3. 发送催单消息（实际项目中可以通过 WebSocket、短信等方式通知商家）
        log.info("催单：订单号 {}", orders.getNumber());

        // 像前端推送消息
        HashMap<String, Object> map = new HashMap<>();
        map.put("type", 2); // 1表示来单提醒  2表示客户催单
        map.put("orderId", orders.getUserId());
        map.put("content", "订单号：" + orders.getNumber());

        webSocketServer.sendToAllClient(JSONUtil.toJsonStr(map));

        // 这里可以添加推送逻辑
    }

    /**
     * 再来一单
     * @param id
     */
    @Override
    @Transactional
    public void repetition(Long id) {
        // 1. 查询订单
        Orders orders = ordersMapper.getById(id);
        if (orders == null) {
            throw new OrderBusinessException(MessageConstant.ORDER_NOT_FOUND);
        }

        // 2. 查询订单明细
        List<OrderDetail> orderDetailList = orderDetailMapper.getByOrderId(id);
        if (orderDetailList == null || orderDetailList.isEmpty()) {
            throw new OrderBusinessException(MessageConstant.ORDER_DETAIL_NOT_FOUND);
        }

        // 3. 将订单明细添加到购物车
        Long userId = BaseContext.getCurrentId();

        for (OrderDetail detail : orderDetailList) {
            ShoppingCart shoppingCart = ShoppingCart.builder()
                    .userId(userId)
                    .name(detail.getName())
                    .image(detail.getImage())
                    .dishId(detail.getDishId())
                    .setmealId(detail.getSetmealId())
                    .dishFlavor(detail.getDishFlavor())
                    .number(detail.getNumber())
                    .amount(detail.getAmount())
                    .build();

            // 检查购物车是否已有该商品
            ShoppingCart existCart = shoppingCartMapper.selectByUserIdAndDishId(shoppingCart);
            if (existCart != null) {
                existCart.setNumber(existCart.getNumber() + detail.getNumber());
                shoppingCartMapper.updateNumberById(existCart);
            } else {
                shoppingCart.setCreateTime(LocalDateTime.now());
                shoppingCartMapper.insert(shoppingCart);
            }
        }
    }

    /**
     * 查询历史订单
     * @param page
     * @param pageSize
     * @param status
     * @return
     */
    @Override
    public PageResult getHistoryOrders(Integer page, Integer pageSize, Integer status) {
        // 1. 获取当前用户 ID
        Long userId = BaseContext.getCurrentId();

        // 2. 构建查询 DTO
        com.linser.dto.HistoryOrdersPageQueryDTO queryDTO =
                new com.linser.dto.HistoryOrdersPageQueryDTO();
        queryDTO.setUserId(userId);
        queryDTO.setPage(page);
        queryDTO.setPageSize(pageSize);
        queryDTO.setStatus(status);

        // 3. 分页查询
        com.github.pagehelper.Page<Orders> page1 = PageHelper.startPage(page, pageSize);
        List<Orders> ordersList = ordersMapper.pageQuery(queryDTO);

        // 4. 获取总记录数
        long total = page1.getTotal();

        // 5. 返回分页结果
        return new PageResult(total, ordersList);

    }

    /**
     * 生成订单号
     * @return
     */
    private String generateOrderNumber() {
        // 使用时间戳 + 随机数生成订单号
        return LocalDateTime.now().toString().replace("-", "")
                .replace(":", "")
                .replace(" ", "")
                .replace(".", "") +
                String.format("%06d", new Random().nextInt(1000000));
    }

    /**
     * 微信退款
     * @param orderNumber
     */
    private void refundWeChatOrder(String orderNumber) {
        // TODO: 调用微信支付退款 API
        log.info("订单退款：{}", orderNumber);
    }
}
