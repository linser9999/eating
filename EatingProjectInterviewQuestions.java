// package com.linser.interview;
//
// /**
//  * ============================================================================
//  *                    外卖项目面试题库 - 深度拷打版
//  * ============================================================================
//  *
//  * 本文件包含针对 eating 外卖项目的完整面试题库，涵盖：
//  * - 复杂业务流程实现
//  * - 数据库设计与优化
//  * - 多表联查实战
//  * - 并发场景处理
//  * - 架构设计思想
//  *
//  * 难度等级：⭐⭐⭐⭐⭐ (高级开发/技术专家面试)
//  *
//  * @author Interview Preparation
//  * @version 1.0.0
//  */
// public class EatingProjectInterviewQuestions {
//
//     // =========================================================================
//     // 第一部分：订单核心业务流程（必考）
//     // =========================================================================
//
//     /**
//      * ============================================================================
//      * 【问题 1】请详细描述订单提交的完整业务流程，包括涉及的所有表和关键代码实现
//      * ============================================================================
//      *
//      * 【考察点】
//      * 1. 业务理解深度
//      * 2. 事务控制能力
//      * 3. 数据一致性保障
//      * 4. 代码实现细节
//      *
//      * 【参考答案】
//      *
//      * 一、业务流程图：
//      *
//      * 用户端操作                          后端处理
//      * ┌─────────────┐                   ┌──────────────────┐
//      * │ 1.选择菜品   │──────────────────>│ 校验购物车数据    │
//      * │ 加入购物车   │                   │ - 检查菜品状态    │
//      * └─────────────┘                   │ - 检查库存        │
//      *         │                         └──────────────────┘
//      *         ▼                                      │
//      * ┌─────────────┐                   ┌──────────────────┐
//      * │ 2.确认订单   │──────────────────>│ 计算订单金额      │
//      * │ 设置地址     │                   │ - 菜品总价        │
//      * │ 选择支付     │                   │ - 打包费          │
//      * └─────────────┘                   │ - 配送费          │
//      *         │                         └──────────────────┘
//      *         ▼                                      │
//      * ┌─────────────┐                   ┌──────────────────┐
//      * │ 3.提交订单   │──────────────────>│ @Transactional    │
//      * │ 调用支付    │                   │ ①插入 orders 表    │
//      * └─────────────┘                   │ ②插入 order_detail│
//      *                                   │ ③清空购物车       │
//      *                                   └──────────────────┘
//      *
//      * 二、涉及的数据表：
//      *
//      * 1. orders 表（订单主表）
//      *    - id: 主键
//      *    - number: 订单号（生成策略：时间戳 + 随机数）
//      *    - status: 订单状态（1 待付款 → 2 待接单 → 3 已接单 → 4 派送中 → 5 已完成）
//      *    - user_id: 用户 ID
//      *    - address_book_id: 地址 ID
//      *    - amount: 实收金额
//      *    - pay_status: 支付状态（0 未支付 1 已支付）
//      *    - order_time: 下单时间
//      *    - 其他字段：remark, phone, address, consignee 等
//      *
//      * 2. order_detail 表（订单明细表）
//      *    - id: 主键
//      *    - order_id: 关联订单 ID（外键）
//      *    - name: 菜品/套餐名称（冗余字段）
//      *    - dish_id / setmeal_id: 菜品或套餐 ID
//      *    - dish_flavor: 口味（如：微辣、不辣）
//      *    - number: 数量
//      *    - amount: 单价（冗余下单时的价格）
//      *    - image: 图片
//      *
//      * 3. shopping_cart 表（购物车表）
//      *    - 用于临时存储用户选择的菜品
//      *    - 订单创建成功后清空
//      *
//      * 三、核心代码实现：
//      */
//     public void question1_orderSubmitProcess() {
//         // 伪代码展示完整流程
//
//         // Step 1: 接收请求参数
//         OrdersSubmitDTO dto = new OrdersSubmitDTO();
//         // dto.getAddressBookId()
//         // dto.getRemark()
//         // dto.getPayMethod()
//
//         // Step 2: 获取当前用户 ID（从 ThreadLocal）
//         Long userId = BaseContext.getCurrentId();
//
//         // Step 3: 查询购物车数据
//         ShoppingCartDTO cartDTO = new ShoppingCartDTO();
//         cartDTO.setUserId(userId);
//         List<ShoppingCart> carts = shoppingCartMapper.list(cartDTO);
//
//         // Step 4: 校验购物车数据
//         if (carts == null || carts.isEmpty()) {
//             throw new ShoppingCartBusinessException("购物车为空，无法下单");
//         }
//
//         // Step 5: 查询地址信息
//         AddressBook addressBook = addressBookMapper.getById(dto.getAddressBookId());
//         if (addressBook == null) {
//             throw new AddressBookBusinessException("地址不存在");
//         }
//
//         // Step 6: 计算订单金额
//         BigDecimal amount = carts.stream()
//                 .map(cart -> cart.getPrice().multiply(BigDecimal.valueOf(cart.getNumber())))
//                 .reduce(BigDecimal.ZERO, BigDecimal::add);
//
//         // Step 7: 生成订单号
//         String orderNumber = UUID.randomUUID().toString().replace("-", "");
//
//         // Step 8: 创建订单（在事务中）
//         Orders order = submitOrder(dto, userId, carts, addressBook, amount, orderNumber);
//
//         // Step 9: 返回订单信息和支付参数
//         OrdersSubmitVO vo = buildSubmitVO(order);
//         return vo;
//     }
//
//     /**
//      * 事务方法：创建订单
//      *
//      * 关键点：
//      * 1. @Transactional 保证原子性
//      * 2. 先插主表，再插从表
//      * 3. 最后清空购物车
//      */
//     // @Transactional(rollbackFor = Exception.class)
//     private Orders submitOrder(OrdersSubmitDTO dto, Long userId,
//                                List<ShoppingCart> carts, AddressBook addressBook,
//                                BigDecimal amount, String orderNumber) {
//
//         // ① 插入订单主表
//         Orders order = Orders.builder()
//                 .number(orderNumber)
//                 .status(Orders.PENDING_PAYMENT)  // 状态：待付款
//                 .userId(userId)
//                 .addressBookId(addressBook.getId())
//                 .orderTime(LocalDateTime.now())
//                 .amount(amount)
//                 .payStatus(Orders.UN_PAID)  // 支付状态：未支付
//                 .payMethod(dto.getPayMethod())
//                 .remark(dto.getRemark())
//                 .phone(addressBook.getPhone())
//                 .address(addressBook.getDetail())
//                 .userName(addressBook.getName())
//                 .consignee(addressBook.getName())
//                 .build();
//
//         ordersMapper.insert(order);
//
//         // ② 批量插入订单明细
//         List<OrderDetail> details = carts.stream()
//                 .map(cart -> OrderDetail.builder()
//                         .orderId(order.getId())
//                         .name(cart.getName())
//                         .dishId(cart.getDishId())
//                         .setmealId(cart.getSetmealId())
//                         .dishFlavor(cart.getDishFlavor())
//                         .number(cart.getNumber())
//                         .amount(cart.getPrice())  // 保存下单时的单价
//                         .image(cart.getImage())
//                         .build())
//                 .collect(Collectors.toList());
//
//         orderDetailMapper.insertBatch(details);
//
//         // ③ 清空购物车
//         shoppingCartMapper.deleteByUserId(userId);
//
//         return order;
//     }
//
//     /**
//      * 【进阶追问】
//      * Q1: 如果订单明细插入失败，如何保证数据一致性？
//      * A: @Transactional 会自动回滚，orders 表的插入也会撤销
//      *
//      * Q2: 订单号生成策略有哪些？如何避免重复？
//      * A:
//      *    - 方案 1: UUID（简单但无排序性）
//      *    - 方案 2: 雪花算法（分布式唯一 ID，推荐）
//      *    - 方案 3: 时间戳 + 随机数 + 机器 ID
//      *    - 数据库唯一索引兜底
//      *
//      * Q3: 为什么要冗余 order_detail 的名称和价格？
//      * A:
//      *    - 快照机制：记录下单时的真实信息
//      *    - 解耦：菜品修改不影响历史订单
//      *    - 性能：减少 JOIN 查询
//      */
//
//
//     // =========================================================================
//     // 第二部分：订单状态流转与定时任务
//     // =========================================================================
//
//     /**
//      * ============================================================================
//      * 【问题 2】订单状态有哪些？如何控制状态流转？超时未支付订单如何处理？
//      * ============================================================================
//      *
//      * 【考察点】
//      * 1. 状态机设计思想
//      * 2. 业务规则理解
//      * 3. 定时任务实现
//      * 4. 异常场景处理
//      *
//      * 【参考答案】
//      *
//      * 一、订单状态定义（6 种状态）：
//      */
//     static class OrderStatusConstants {
//         // 订单状态
//         public static final Integer PENDING_PAYMENT = 1;      // 待付款
//         public static final Integer TO_BE_CONFIRMED = 2;      // 待接单
//         public static final Integer CONFIRMED = 3;            // 已接单
//         public static final Integer DELIVERY_IN_PROGRESS = 4; // 派送中
//         public static final Integer COMPLETED = 5;            // 已完成
//         public static final Integer CANCELLED = 6;            // 已取消
//
//         // 支付状态
//         public static final Integer UN_PAID = 0;              // 未支付
//         public static final Integer PAID = 1;                 // 已支付
//         public static final Integer REFUND = 2;               // 退款
//     }
//
//     /**
//      * 二、状态流转图：
//      *
//      *                    ┌─────────────┐
//      *                    │  1.待付款   │
//      *                    └──────┬──────┘
//      *                           │
//      *              ┌────────────┼────────────┐
//      *              │            │            │
//      *         支付成功       用户取消     超时未支付
//      *              │            │            │
//      *              ▼            │            │
//      *    ┌─────────────┐        │            │
//      *    │  2.待接单   │◄───────┘            │
//      *    └──────┬──────┘                     │
//      *           │                            │
//      *      ┌────┴────┐                       │
//      *      │         │                       │
//      *   商家接单   商家拒绝                   │
//      *      │         │                       │
//      *      ▼         │                       │
//      * ┌─────────┐    │                       │
//      * │3.已接单 │    │                       │
//      * └────┬────┘    │                       │
//      *      │         │                       │
//      *      ▼         │                       │
//      * ┌─────────┐    │                       │
//      * │4.派送中 │    │                       │
//      * └────┬────┘    │                       │
//      *      │         │                       │
//      *      ▼         │                       │
//      * ┌─────────┐    │                       │
//      * │5.已完成 │    │                       │
//      * └─────────┘    │                       │
//      *                │                       │
//      *                └───────────┬───────────┘
//      *                            │
//      *                      ┌────▼─────┐
//      *                      │6.已取消   │
//      *                      └──────────┘
//      *
//      * 三、状态控制代码实现：
//      */
//     public void question2_orderStatusControl() {
//         // 场景 1: 用户取消订单（待付款状态）
//         cancelOrder(orderId, "用户主动取消");
//
//         // 场景 2: 商家接单
//         confirmOrder(orderId);
//
//         // 场景 3: 商家拒单
//         rejectionOrder(orderId, "食材不足");
//
//         // 场景 4: 开始派送
//         deliveryInProgress(orderId);
//
//         // 场景 5: 确认完成
//         completeOrder(orderId);
//     }
//
//     /**
//      * 取消订单实现（带状态校验）
//      */
//     // @Transactional
//     public void cancelOrder(Long orderId, String reason) {
//         Orders order = ordersMapper.selectById(orderId);
//
//         // 关键：状态校验（防止状态跳跃）
//         if (!Objects.equals(order.getStatus(), OrderStatusConstants.PENDING_PAYMENT)) {
//             throw new OrderBusinessException("订单状态不正确，无法取消");
//         }
//
//         // 更新订单状态
//         Orders updateOrder = Orders.builder()
//                 .id(orderId)
//                 .status(OrderStatusConstants.CANCELLED)
//                 .cancelReason(reason)
//                 .cancelTime(LocalDateTime.now())
//                 .build();
//
//         ordersMapper.update(updateOrder);
//
//         // TODO: 如果已支付，需要发起退款
//         if (order.getPayStatus() == OrderStatusConstants.PAID) {
//             refund(orderId);
//         }
//     }
//
//     /**
//      * 商家接单实现
//      */
//     // @Transactional
//     public void confirmOrder(Long orderId) {
//         Orders order = ordersMapper.selectById(orderId);
//
//         // 状态校验：必须是待接单状态
//         if (!Objects.equals(order.getStatus(), OrderStatusConstants.TO_BE_CONFIRMED)) {
//             throw new OrderBusinessException("订单状态不正确，无法接单");
//         }
//
//         // 更新状态为已接单
//         Orders updateOrder = Orders.builder()
//                 .id(orderId)
//                 .status(OrderStatusConstants.CONFIRMED)
//                 .build();
//
//         ordersMapper.update(updateOrder);
//
//         // WebSocket 推送消息给用户
//         webSocketServer.sendToAllClient(JSON.toJSONString(Map.of(
//                 "type", "ORDER_CONFIRMED",
//                 "orderId", orderId
//         )));
//     }
//
//     /**
//      * 四、超时未支付订单处理（定时任务）
//      *
//      * 实现方案对比：
//      *
//      * 方案 1: Spring Task（当前项目使用）
//      *    优点：简单、易实现
//      *    缺点：分布式环境需加锁、实时性一般
//      *
//      * 方案 2: Redis 过期监听
//      *    优点：实时性好
//      *    缺点：可靠性差（可能丢失事件）、性能开销大
//      *
//      * 方案 3: RabbitMQ 延迟队列
//      *    优点：可靠、支持分布式
//      *    缺点：架构复杂、需维护 MQ
//      *
//      * 方案 4: 时间轮算法
//      *    优点：高性能
//      *    缺点：实现复杂
//      */
//
//     /**
//      * Spring Task 实现示例：
//      */
//     // @Component
//     static class OrderTimeoutTask {
//
//         // @Autowired
//         // private OrdersMapper ordersMapper;
//
//         /**
//          * 每分钟执行一次
//          */
//         // @Scheduled(cron = "0 * * * * ?")
//         public void processTimeoutOrders() {
//             System.out.println("=== 开始处理超时未支付订单 ===");
//
//             // 计算过期时间（15 分钟前）
//             LocalDateTime expireTime = LocalDateTime.now().minusMinutes(15);
//
//             // 构建查询条件
//             Map<String, Object> params = new HashMap<>();
//             params.put("status", OrderStatusConstants.PENDING_PAYMENT);
//             params.put("endTime", expireTime);
//
//             // 查询超时订单
//             List<Orders> timeoutOrders = ordersMapper.selectByMap(params);
//
//             System.out.println("找到超时订单数量：" + timeoutOrders.size());
//
//             // 批量取消
//             for (Orders order : timeoutOrders) {
//                 try {
//                     cancelOrder(order.getId(), "超时未支付");
//                     System.out.println("取消订单：" + order.getNumber());
//                 } catch (Exception e) {
//                     System.err.println("取消订单失败：" + order.getId());
//                     // 记录日志，人工介入
//                 }
//             }
//         }
//     }
//
//     /**
//      * 【进阶追问】
//      * Q1: 定时任务重复执行怎么办？（分布式环境下多台机器同时执行）
//      * A:
//      *    - 方案 1: 数据库乐观锁（update orders set status=6 where id=? and status=1）
//      *    - 方案 2: Redis 分布式锁（@Scheduled 前加锁）
//      *    - 方案 3: XXL-JOB 等分布式任务调度平台（推荐）
//      *
//      * Q2: 如果定时任务挂了，如何补偿？
//      * A:
//      *    - 对账任务：每小时扫描一次超时订单
//      *    - 监控告警：任务失败发送钉钉/企业微信通知
//      *
//      * Q3: 为什么选择 15 分钟？可以配置吗？
//      * A:
//      *    - 业务需求（给用户足够的支付时间）
//      *    - 应该抽取到配置文件：order.timeout.minutes=15
//      */
//
//
//     // =========================================================================
//     // 第三部分：数据库设计与多表联查
//     // =========================================================================
//
//     /**
//      * ============================================================================
//      * 【问题 3】菜品和口味是一对多关系，数据库如何设计？MyBatis 如何实现一对多映射？
//      * ============================================================================
//      *
//      * 【考察点】
//      * 1. 数据库范式设计
//      * 2. MyBatis 结果映射
//      * 3. 复杂 SQL 编写
//      *
//      * 【参考答案】
//      *
//      * 一、数据库表设计：
//      */
//     static class DishTableDesign {
//         // dish 表（主表）
//         String dishTableDDL = """
//             CREATE TABLE `dish` (
//               `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
//               `name` varchar(255) NOT NULL COMMENT '菜品名称',
//               `category_id` bigint(20) NOT NULL COMMENT '分类 id',
//               `price` decimal(10,2) DEFAULT NULL COMMENT '菜品价格',
//               `image` varchar(255) DEFAULT NULL COMMENT '图片',
//               `description` varchar(255) DEFAULT NULL COMMENT '描述信息',
//               `status` int(11) DEFAULT '1' COMMENT '0 停售 1 起售',
//               `create_time` datetime DEFAULT NULL,
//               `update_time` datetime DEFAULT NULL,
//               `create_user` bigint(20) DEFAULT NULL,
//               `update_user` bigint(20) DEFAULT NULL,
//               PRIMARY KEY (`id`),
//               KEY `idx_category_id` (`category_id`)
//             ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品表';
//             """;
//
//         // dish_flavor 表（从表）
//         String flavorTableDDL = """
//             CREATE TABLE `dish_flavor` (
//               `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
//               `dish_id` bigint(20) NOT NULL COMMENT '菜品 id',
//               `name` varchar(50) DEFAULT NULL COMMENT '口味名称 (如：辣度)',
//               `value` varchar(255) DEFAULT NULL COMMENT '口味选项 JSON 数组',
//               PRIMARY KEY (`id`),
//               KEY `idx_dish_id` (`dish_id`)
//             ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜品口味表';
//             """;
//
//         // 示例数据
//         String exampleData = """
//             -- dish 表数据
//             INSERT INTO dish VALUES
//             (1, '鱼香肉丝', 1, 38.00, 'yxr.jpg', '经典川菜', 1, ...);
//
//             -- dish_flavor 表数据
//             INSERT INTO dish_flavor VALUES
//             (1, 1, '辣度', '["不辣","微辣","中辣","重辣"]'),
//             (2, 1, '甜度', '["不甜","微甜","正常"]'),
//             (3, 1, '份量', '["小份","中份","大份"]');
//             """;
//     }
//
//     /**
//      * 二、MyBatis 一对多映射实现：
//      *
//      * Mapper XML 配置：
//      */
//     static class DishMapperXml {
//         String resultMapConfig = """
//             <!-- 菜品 + 口味 一对多映射 -->
//             <resultMap id="DishWithFlavorMap" type="com.linser.entity.Dish">
//                 <!-- 主表映射 -->
//                 <id property="id" column="d_id"/>
//                 <result property="name" column="name"/>
//                 <result property="categoryId" column="category_id"/>
//                 <result property="price" column="price"/>
//                 <result property="image" column="image"/>
//                 <result property="description" column="description"/>
//                 <result property="status" column="status"/>
//
//                 <!-- 从表映射（一对多） -->
//                 <collection property="flavors" ofType="com.linser.entity.DishFlavor">
//                     <id property="id" column="f_id"/>
//                     <result property="dishId" column="dish_id"/>
//                     <result property="name" column="f_name"/>
//                     <result property="value" column="f_value"/>
//                 </collection>
//             </resultMap>
//
//             <!-- 查询语句 -->
//             <select id="selectWithFlavor" resultMap="DishWithFlavorMap">
//                 SELECT
//                     d.id as d_id,
//                     d.name,
//                     d.category_id,
//                     d.price,
//                     d.image,
//                     d.description,
//                     d.status,
//                     f.id as f_id,
//                     f.dish_id,
//                     f.name as f_name,
//                     f.value as f_value
//                 FROM dish d
//                 LEFT JOIN dish_flavor f ON d.id = f.dish_id
//                 WHERE d.id = #{id}
//             </select>
//             """;
//     }
//
//     /**
//      * 三、Service 层调用：
//      */
//     public void question3_dishWithFlavor() {
//         // 查询菜品详情（含口味）
//         Long dishId = 1L;
//         Dish dish = dishMapper.selectWithFlavor(dishId);
//
//         // 输出结果
//         System.out.println("菜品名称：" + dish.getName());
//         System.out.println("价格：" + dish.getPrice());
//
//         // 遍历口味
//         for (DishFlavor flavor : dish.getFlavors()) {
//             System.out.println("口味名称：" + flavor.getName());
//             System.out.println("口味选项：" + flavor.getValue());
//             // 口味选项是 JSON 数组：["不辣","微辣","中辣","重辣"]
//         }
//     }
//
//     /**
//      * 【进阶追问】
//      * Q1: 如果只需要查询菜品基本信息，不需要口味，如何优化？
//      * A: 使用不同的 ResultMap，只映射主表字段
//      *
//      * Q2: value 字段存储 JSON 数组有什么优缺点？
//      * A:
//      *    优点：灵活、可扩展
//      *    缺点：无法直接查询（需用 JSON_EXTRACT）
//      *
//      * Q3: 如果要统计每个口味的被选次数，如何实现？
//      * A:
//      *    - 新增统计表 dish_flavor_statistic
//      *    - 用户下单时记录
//      *    - 定时任务聚合统计
//      */
//
//
//     // =========================================================================
//     // 第四部分：套餐与菜品的关联关系
//     // =========================================================================
//
//     /**
//      * ============================================================================
//      * 【问题 4】套餐和菜品是什么关系？为什么要冗余字段？查询套餐详情时如何优化？
//      * ============================================================================
//      *
//      * 【考察点】
//      * 1. 多对多关系设计
//      * 2. 冗余字段权衡
//      * 3. 查询性能优化
//      *
//      * 【参考答案】
//      *
//      * 一、关系模型：
//      *
//      * setmeal（套餐表） ←→ setmeal_dish（关联表） ←→ dish（菜品表）
//      *       1                    N                        N
//      *
//      * 这是典型的多对多关系，通过中间表解耦
//      *
//      * 二、表结构设计：
//      */
//     static class SetmealTableDesign {
//         String setmealTableDDL = """
//             CREATE TABLE `setmeal` (
//               `id` bigint(20) NOT NULL AUTO_INCREMENT,
//               `category_id` bigint(20) NOT NULL COMMENT '分类 id',
//               `name` varchar(255) NOT NULL COMMENT '套餐名称',
//               `type` int(11) DEFAULT NULL COMMENT '套餐类别 1 单人餐 2 双人餐',
//               `price` decimal(10,2) DEFAULT NULL COMMENT '套餐价格',
//               `status` int(11) DEFAULT '1' COMMENT '0 停用 1 启用',
//               `image` varchar(255) DEFAULT NULL,
//               `description` varchar(255) DEFAULT NULL,
//               PRIMARY KEY (`id`)
//             ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
//             """;
//
//         String setmealDishTableDDL = """
//             CREATE TABLE `setmeal_dish` (
//               `id` bigint(20) NOT NULL AUTO_INCREMENT,
//               `setmeal_id` bigint(20) NOT NULL COMMENT '套餐 id',
//               `dish_id` bigint(20) NOT NULL COMMENT '菜品 id',
//               `name` varchar(255) DEFAULT NULL COMMENT '菜品名称 (冗余)',
//               `price` decimal(10,2) DEFAULT NULL COMMENT '菜品单价 (冗余)',
//               `copies` int(11) DEFAULT NULL COMMENT '份数',
//               PRIMARY KEY (`id`),
//               KEY `idx_setmeal_id` (`setmeal_id`),
//               KEY `idx_dish_id` (`dish_id`)
//             ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
//             """;
//
//         /**
//          * 三、为什么要冗余 name 和 price 字段？
//          *
//          * 优点：
//          * 1. 查询优化：查询套餐详情时无需 JOIN dish 表
//          *    - 优化前：SELECT ... FROM setmeal s JOIN setmeal_dish sd JOIN dish d
//          *    - 优化后：SELECT ... FROM setmeal s JOIN setmeal_dish sd
//          *
//          * 2. 数据快照：记录创建套餐时的菜品信息
//          *    - 即使后续菜品改名、改价，套餐显示的历史数据不变
//          *    - 符合业务逻辑（套餐价格是固定的）
//          *
//          * 3. 解耦：降低套餐和菜品的耦合度
//          *    - 删除菜品不影响套餐历史数据
//          *
//          * 缺点：
//          * 1. 数据冗余：占用更多存储空间
//          * 2. 一致性问题：需要明确业务语义（是否同步更新）
//          */
//     }
//
//     /**
//      * 四、查询套餐详情实现：
//      */
//     static class SetmealMapperXml {
//         String selectSetmealWithDishes = """
//             <!-- 套餐 + 菜品 一对多映射 -->
//             <resultMap id="SetmealWithDishesMap" type="com.linser.entity.Setmeal">
//                 <id property="id" column="s_id"/>
//                 <result property="name" column="s_name"/>
//                 <result property="price" column="s_price"/>
//                 <result property="status" column="s_status"/>
//
//                 <collection property="setmealDishes" ofType="com.linser.entity.SetmealDish">
//                     <id property="id" column="sd_id"/>
//                     <result property="setmealId" column="setmeal_id"/>
//                     <result property="dishId" column="dish_id"/>
//                     <result property="name" column="sd_name"/>
//                     <result property="price" column="sd_price"/>
//                     <result property="copies" column="copies"/>
//                 </collection>
//             </resultMap>
//
//             <select id="selectWithDishes" resultMap="SetmealWithDishesMap">
//                 SELECT
//                     s.id as s_id,
//                     s.name as s_name,
//                     s.price as s_price,
//                     s.status as s_status,
//                     sd.id as sd_id,
//                     sd.setmeal_id,
//                     sd.dish_id,
//                     sd.name as sd_name,
//                     sd.price as sd_price,
//                     sd.copies
//                 FROM setmeal s
//                 LEFT JOIN setmeal_dish sd ON s.id = sd.setmeal_id
//                 WHERE s.id = #{id} AND s.status = 1
//             </select>
//             """;
//     }
//
//     /**
//      * 【进阶追问】
//      * Q1: 如果菜品表的名称修改了，套餐中的冗余字段要不要同步？
//      * A: **不同步！** 这是历史快照数据，应该保持不变。如果需要实时名称，应该：
//      *    - 方案 1: 查询时 JOIN dish 表获取最新名称
//      *    - 方案 2: 前端展示时标注"套餐创建时的名称"
//      *
//      * Q2: 套餐价格是如何计算的？
//      * A:
//      *    - 套餐价格 ≠ 菜品价格之和（通常更优惠）
//      *    - 套餐价格是独立字段，手动设置
//      *    - 可以在 Service 层校验：套餐价格 < 菜品总价
//      *
//      * Q3: 如何删除套餐？
//      * A:
//      *    - 先检查套餐状态（停售才能删除）
//      *    - 删除关联表数据（setmeal_dish）
//      *    - 删除套餐主表数据（setmeal）
//      *    - 事务控制
//      */
//
//
//     // =========================================================================
//     // 第五部分：订单分页查询与多表联查
//     // =========================================================================
//
//     /**
//      * ============================================================================
//      * 【问题 5】订单分页查询涉及多表联查，如何优化性能？有一对多关系如何处理？
//      * ============================================================================
//      *
//      * 【考察点】
//      * 1. 复杂 SQL 编写
//      * 2. 分页查询优化
//      * 3. 一对多数据处理
//      *
//      * 【参考答案】
//      *
//      * 一、业务需求：
//      * - 分页查询订单列表（每页 10 条）
//      * - 支持条件过滤（订单号、手机号、状态、时间范围）
//      * - 每个订单包含多个菜品明细（一对多）
//      *
//      * 二、传统方案及问题：
//      */
//     static class TraditionalApproach {
//         String problemSql = """
//             -- 问题 SQL：直接 LEFT JOIN 会导致数据膨胀
//             SELECT o.*, od.*
//             FROM orders o
//             LEFT JOIN order_detail od ON o.id = od.order_id
//             WHERE o.status = 5
//             LIMIT 0, 10;
//
//             -- 问题：
//             -- 1. 一个订单有 N 个菜品 → 返回 N 行数据
//             -- 2. LIMIT 10 实际只得到 10/M 个订单（M 为平均菜品数）
//             -- 3. 数据重复传输（订单信息重复 N 次）
//             """;
//     }
//
//     /**
//      * 三、优化方案：分步查询
//      *
//      * Step 1: 先查询订单列表（分页）
//      */
//     static class OptimizedApproach {
//         String step1 = """
//             -- 第一步：查询订单列表（不涉及明细）
//             SELECT id, number, status, amount, order_time, ...
//             FROM orders
//             WHERE status = 5
//             ORDER BY order_time DESC
//             LIMIT 0, 10;
//
//             -- 假设返回 10 个订单 ID: [1,2,3,4,5,6,7,8,9,10]
//             """;
//
//         String step2 = """
//             -- 第二步：批量查询订单明细
//             SELECT * FROM order_detail
//             WHERE order_id IN (1,2,3,4,5,6,7,8,9,10);
//
//             -- 一次性获取所有明细，内存组装
//             """;
//
//         /**
//          * Java 代码实现：
//          */
//         public PageResult<OrderVO> pageQuery(OrderPageQueryDTO dto) {
//             // ① 查询订单列表（分页）
//             List<Orders> orders = ordersMapper.pageQuery2(dto);
//
//             if (orders.isEmpty()) {
//                 return PageResult.empty();
//             }
//
//             // ② 提取订单 ID 集合
//             List<Long> orderIds = orders.stream()
//                     .map(Orders::getId)
//                     .collect(Collectors.toList());
//
//             // ③ 批量查询订单明细
//             List<OrderDetail> details = orderDetailMapper.selectByOrderIds(orderIds);
//
//             // ④ 内存组装：按订单 ID 分组
//             Map<Long, List<OrderDetail>> detailMap = details.stream()
//                     .collect(Collectors.groupingBy(OrderDetail::getOrderId));
//
//             // ⑤ 填充到 VO
//             List<OrderVO> orderVOList = orders.stream().map(order -> {
//                 OrderVO vo = BeanUtils.copyProperties(order, OrderVO.class);
//                 vo.setOrderDetailList(detailMap.getOrDefault(order.getId(), Collections.emptyList()));
//                 return vo;
//             }).collect(Collectors.toList());
//
//             // ⑥ 返回分页结果
//             long total = ordersMapper.countByMap(dto);
//             return new PageResult<>(total, orderVOList);
//         }
//     }
//
//     /**
//      * 四、MyBatis 实现（如果坚持用一对多映射）：
//      */
//     static class OrdersMapperXml {
//         String pageQueryXml = """
//             <!-- 订单分页查询（一对多映射） -->
//             <resultMap id="OrderPageQueryResult" type="com.linser.entity.Orders">
//                 <!-- 订单主表 -->
//                 <id property="id" column="o_id"/>
//                 <result property="number" column="number"/>
//                 <result property="status" column="status"/>
//                 <result property="amount" column="amount"/>
//
//                 <!-- 订单明细（一对多） -->
//                 <collection property="orderDetailList" ofType="com.linser.entity.OrderDetail">
//                     <id property="id" column="od_id"/>
//                     <result property="name" column="od_name"/>
//                     <result property="number" column="od_number"/>
//                     <result property="amount" column="od_amount"/>
//                 </collection>
//             </resultMap>
//
//             <select id="pageQuery2" resultMap="OrderPageQueryResult">
//                 SELECT
//                     o.id as o_id,
//                     o.number,
//                     o.status,
//                     o.amount,
//                     o.order_time,
//                     od.id as od_id,
//                     od.name as od_name,
//                     od.number as od_number,
//                     od.amount as od_amount
//                 FROM orders o
//                 LEFT JOIN order_detail od ON o.id = od.order_id
//                 <where>
//                     <if test="number != null and number != ''">
//                         AND o.number LIKE CONCAT('%', #{number}, '%')
//                     </if>
//                     <if test="phone != null and phone != ''">
//                         AND o.phone LIKE CONCAT('%', #{phone}, '%')
//                     </if>
//                     <if test="status != null">
//                         AND o.status = #{status}
//                     </if>
//                     <if test="beginTime != null">
//                         AND o.order_time &gt;= #{beginTime}
//                     </if>
//                     <if test="endTime != null">
//                         AND o.order_time &lt;= #{endTime}
//                     </if>
//                 </where>
//                 ORDER BY o.order_time DESC
//             </select>
//             """;
//     }
//
//     /**
//      * 【性能对比】
//      *
//      * 方案一：一对多 JOIN（不推荐）
//      *    - 查询次数：1 次
//      *    - 返回行数：10 个订单 × 平均 3 个菜 = 30 行
//      *    - 数据传输：订单信息重复 3 次
//      *    - 内存消耗：MyBatis 自动去重，但有性能损耗
//      *
//      * 方案二：分步查询（推荐）
//      *    - 查询次数：2 次（1 次订单 + 1 次明细）
//      *    - 返回行数：10 个订单 + 30 个明细 = 40 行
//      *    - 数据传输：无冗余
//      *    - 内存消耗：手动分组，可控
//      *
//      * 结论：分步查询性能更优，尤其是大数据量场景
//      *
//      * 【进阶追问】
//      * Q1: 分步查询会不会导致 N+1 问题？
//      * A: 不会！N+1 是循环查询数据库，这里是批量查询（IN 语句）
//      *
//      * Q2: 如果订单明细特别多（如 50 个菜），如何优化？
//      * A:
//      *    - 懒加载：默认不加载明细，点击展开再查
//      *    - 限制返回：只返回前 5 个菜品，显示"等 N 个菜品"
//      *
//      * Q3: 索引如何优化？
//      * A:
//      *    - orders 表：idx_status_createtime (status, order_time)
//      *    - order_detail 表：idx_order_id (order_id)
//      */
//
//
//     // =========================================================================
//     // 第六部分：报表统计功能
//     // =========================================================================
//
//     /**
//      * ============================================================================
//      * 【问题 6】如何实现营业额统计、订单量统计、销量排名等报表功能？
//      * ============================================================================
//      *
//      * 【考察点】
//      * 1. 聚合查询能力
//      * 2. 日期范围处理
//      * 3. 数据可视化
//      *
//      * 【参考答案】
//      *
//      * 一、报表类型：
//      *
//      * 1. 营业额报表（Turnover Report）
//      *    - 统计指定日期范围内每天的营业额
//      *    - 折线图展示趋势
//      *
//      * 2. 订单量报表（Order Report）
//      *    - 统计每天的有效订单数、无效订单数
//      *    - 柱状图对比
//      *
//      * 3. 销量排名（Sales Top10）
//      *    - 统计菜品/套餐销量前 10 名
//      *    - 排行榜展示
//      *
//      * 二、营业额统计实现：
//      */
//     public void question6_turnoverStatistics() {
//         // 需求：统计 2025-01-01 到 2025-01-07 的每日营业额
//         LocalDate beginDate = LocalDate.of(2025, 1, 1);
//         LocalDate endDate = LocalDate.of(2025, 1, 7);
//
//         List<BigDecimal> turnoverList = new ArrayList<>();
//
//         // 遍历日期范围（关键：即使某天没有数据也要补 0）
//         LocalDate currentDate = beginDate;
//         while (!currentDate.isAfter(endDate)) {
//             LocalDateTime beginTime = LocalDateTime.of(currentDate, LocalTime.MIN);
//             LocalDateTime endTime = LocalDateTime.of(currentDate, LocalTime.MAX);
//
//             // 查询当天已完成订单的营业额
//             Map<String, Object> params = new HashMap<>();
//             params.put("status", Orders.COMPLETED);  // 只统计已完成订单
//             params.put("begin", beginTime);
//             params.put("end", endTime);
//
//             Double turnover = ordersMapper.sumByMap(params);
//
//             // 处理空值
//             turnoverList.add(turnover != null ? new BigDecimal(turnover) : BigDecimal.ZERO);
//
//             currentDate = currentDate.plusDays(1);
//         }
//
//         // 返回结果
//         TurnoverReportVO vo = TurnoverReportVO.builder()
//                 .dateList("[\"01-01\",\"01-02\",...,\"01-07\"]")
//                 .turnoverList("[1200.50,1500.00,...,980.00]")
//                 .build();
//     }
//
//     /**
//      * SQL 实现：
//      */
//     static class ReportMapperXml {
//         String turnoverSql = """
//             -- 营业额统计（按天分组）
//             SELECT
//                 DATE(order_time) as date,
//                 SUM(amount) as turnover
//             FROM orders
//             WHERE status = 5  -- 已完成订单
//               AND order_time BETWEEN #{beginTime} AND #{endTime}
//             GROUP BY DATE(order_time)
//             ORDER BY date ASC;
//
//             -- 注意：这个查询只会返回有订单的日期
//             -- 需要在 Java 代码中补全缺失的日期（填 0）
//             """;
//
//         String salesTop10Sql = """
//             -- 销量排名 TOP10
//             SELECT
//                 od.name,
//                 SUM(od.number) as total_number
//             FROM order_detail od
//             INNER JOIN orders o ON od.order_id = o.id
//             WHERE o.status = 5  -- 已完成订单
//               AND o.order_time BETWEEN #{beginTime} AND #{endTime}
//             GROUP BY od.name
//             HAVING total_number > 0
//             ORDER BY total_number DESC
//             LIMIT 10;
//             """;
//     }
//
//     /**
//      * 三、数据概览（今日实时数据）：
//      */
//     public WorkspaceDataVO getWorkspaceData() {
//         // 1. 时间范围：今天 00:00:00 到现在
//         LocalDateTime begin = LocalDateTime.now().with(LocalTime.MIN);
//         LocalDateTime end = LocalDateTime.now();
//
//         // 2. 查询各项指标
//         Integer totalOrderCount = ordersMapper.countByTimeRange(begin, end);
//
//         Map<String, Object> validOrderParams = new HashMap<>();
//         validOrderParams.put("status", Orders.COMPLETED);
//         validOrderParams.put("beginTime", begin);
//         validOrderParams.put("endTime", end);
//         Integer validOrderCount = ordersMapper.countByMap(validOrderParams);
//
//         Double totalRevenue = ordersMapper.sumByMap(validOrderParams);
//
//         Integer cancelledOrderCount = totalOrderCount - validOrderCount;
//
//         // 3. 计算完成率
//         double completionRate = totalOrderCount > 0
//                 ? (double) validOrderCount / totalOrderCount
//                 : 0.0;
//
//         // 4. 返回 VO
//         return WorkspaceDataVO.builder()
//                 .totalOrderCount(totalOrderCount)
//                 .validOrderCount(validOrderCount)
//                 .cancelledOrderCount(cancelledOrderCount)
//                 .totalRevenue(new BigDecimal(totalRevenue))
//                 .orderCompletionRate(completionRate)
//                 .build();
//     }
//
//     /**
//      * 【进阶追问】
//      * Q1: 如果数据量很大（百万级订单），统计查询很慢怎么办？
//      * A:
//      *    - 方案 1: 预计算（定时任务每小时统计一次，存入统计表）
//      *    - 方案 2: 读写分离（统计查询走从库）
//      *    - 方案 3: OLAP 引擎（ClickHouse、Elasticsearch）
//      *
//      * Q2: 为什么营业额只统计已完成订单？
//      * A:
//      *    - 财务准确性：已完成的订单才是真实收入
//      *    - 待付款/已取消订单不应计入
//      *
//      * Q3: 如果要按月统计，如何优化？
//      * A:
//      *    - 按月分组：GROUP BY DATE_FORMAT(order_time, '%Y-%m')
//      *    - 建立月度汇总表：monthly_turnover
//      */
//
//
//     // =========================================================================
//     // 第七部分：并发场景与幂等性
//     // =========================================================================
//
//     /**
//      * ============================================================================
//      * 【问题 7】如何防止订单超卖？微信支付回调如何保证幂等性？
//      * ============================================================================
//      *
//      * 【考察点】
//      * 1. 并发控制
//      * 2. 幂等性设计
//      * 3. 分布式事务
//      *
//      * 【参考答案】
//      *
//      * 一、超卖问题场景：
//      *
//      * 场景：某菜品库存只有 10 份，但瞬间来了 20 个用户同时下单
//      *
//      * 问题代码：
//      */
//     public void question7_oversellProblem() {
//         // ❌ 错误示范：先查后改，存在竞态条件
//         Dish dish = dishMapper.selectById(dishId);
//         if (dish.getStock() >= quantity) {
//             // 线程 A 和线程 B 同时通过这个检查
//             dish.setStock(dish.getStock() - quantity);
//             dishMapper.update(dish);
//             // 结果：库存变成负数！
//         }
//     }
//
//     /**
//      * 解决方案一：数据库乐观锁
//      */
//     static class OptimisticLockSolution {
//         String updateSql = """
//             -- 添加版本号字段
//             ALTER TABLE dish ADD COLUMN version INT DEFAULT 0;
//
//             -- 更新时检查库存和版本号
//             UPDATE dish
//             SET stock = stock - #{quantity},
//                 version = version + 1
//             WHERE id = #{id}
//               AND stock >= #{quantity}
//               AND version = #{oldVersion};
//
//             -- Java 代码
//             public void reduceStock(Long dishId, Integer quantity, Integer oldVersion) {
//                 int affectedRows = dishMapper.reduceStock(dishId, quantity, oldVersion);
//                 if (affectedRows == 0) {
//                     throw new BusinessException("库存不足或数据已被修改");
//                 }
//             }
//             """;
//
//         /**
//          * 优点：简单、性能好
//          * 缺点：高并发下失败率高（需要重试）
//          */
//     }
//
//     /**
//      * 解决方案二：Redis 分布式锁
//      */
//     static class DistributedLockSolution {
//         public void reduceStockWithLock(Long dishId, Integer quantity) {
//             String lockKey = "dish:lock:" + dishId;
//             RLock lock = redissonClient.getLock(lockKey);
//
//             boolean locked = false;
//             try {
//                 // 尝试加锁（最多等待 5 秒，锁定 30 秒后自动释放）
//                 locked = lock.tryLock(5, 30, TimeUnit.SECONDS);
//
//                 if (locked) {
//                     Dish dish = dishMapper.selectById(dishId);
//                     if (dish.getStock() < quantity) {
//                         throw new BusinessException("库存不足");
//                     }
//
//                     dish.setStock(dish.getStock() - quantity);
//                     dishMapper.update(dish);
//                 } else {
//                     throw new BusinessException("系统繁忙，请稍后再试");
//                 }
//             } catch (InterruptedException e) {
//                 Thread.currentThread().interrupt();
//                 throw new RuntimeException("获取锁失败", e);
//             } finally {
//                 if (locked && lock.isHeldByCurrentThread()) {
//                     lock.unlock();
//                 }
//             }
//         }
//
//         /**
//          * 优点：强一致性
//          * 缺点：性能下降、需处理死锁
//          */
//     }
//
//     /**
//      * 解决方案三：Redis 预扣减库存（秒杀场景）
//      */
//     static class RedisPreDeductSolution {
//         String luaScript = """
//             -- Lua 脚本保证原子性
//             local stock = tonumber(redis.call('GET', KEYS[1]))
//             if stock >= tonumber(ARGV[1]) then
//                 redis.call('DECRBY', KEYS[1], ARGV[1])
//                 return 1
//             else
//                 return 0
//             end
//             """;
//
//         public boolean preDeductStock(String dishId, Integer quantity) {
//             String key = "dish:stock:" + dishId;
//
//             DefaultRedisScript<Long> script = new DefaultRedisScript<>();
//             script.setLocation(new ClassPathResource("lua/deduct_stock.lua"));
//             script.setResultType(Long.class);
//
//             Long result = redisTemplate.execute(
//                     script,
//                     Collections.singletonList(key),
//                     quantity.toString()
//             );
//
//             return result != null && result == 1;
//         }
//
//         /**
//          * 流程：
//          * 1. 用户下单 → Redis 预扣减库存
//          * 2. 扣减成功 → 创建订单（异步）
//          * 3. 扣减失败 → 返回"已售罄"
//          * 4. 定时任务同步 Redis 和 DB 库存
//          *
//          * 优点：高性能、抗并发
//          * 缺点：架构复杂、需处理不一致
//          */
//     }
//
//     /**
//      * 二、微信支付回调幂等性
//      *
//      * 问题场景：
//      * - 微信服务器会多次推送支付结果（最多 10 次）
//      * - 网络超时、服务重启可能导致重复处理
//      *
//      * 解决方案：
//      */
//     static class IdempotencySolution {
//         /**
//          * 方案一：唯一索引防重
//          */
//         String uniqueIndexSql = """
//             -- 创建支付流水表（交易流水号唯一索引）
//             CREATE TABLE payment_flow (
//               id BIGINT PRIMARY KEY AUTO_INCREMENT,
//               order_id BIGINT NOT NULL,
//               trade_no VARCHAR(100) NOT NULL COMMENT '微信交易流水号',
//               amount DECIMAL(10,2),
//               pay_time DATETIME,
//               UNIQUE KEY uk_trade_no (trade_no)
//             );
//
//             -- 插入时会报 DuplicateKeyException
//             """;
//
//         // @Transactional
//         public void handlePaymentNotify(String orderId, String tradeNo, BigDecimal amount) {
//             try {
//                 // ① 检查订单是否已支付
//                 Orders order = ordersMapper.selectById(Long.valueOf(orderId));
//                 if (order.getPayStatus() == Orders.PAID) {
//                     log.info("订单已支付，忽略回调：{}", orderId);
//                     return;
//                 }
//
//                 // ② 插入支付流水（唯一索引防重）
//                 PaymentFlow flow = PaymentFlow.builder()
//                         .orderId(Long.valueOf(orderId))
//                         .tradeNo(tradeNo)
//                         .amount(amount)
//                         .payTime(LocalDateTime.now())
//                         .build();
//                 paymentFlowMapper.insert(flow);
//
//                 // ③ 更新订单状态
//                 Orders updateOrder = Orders.builder()
//                         .id(Long.valueOf(orderId))
//                         .payStatus(Orders.PAID)
//                         .status(Orders.TO_BE_CONFIRMED)
//                         .checkoutTime(LocalDateTime.now())
//                         .build();
//                 ordersMapper.update(updateOrder);
//
//             } catch (DuplicateKeyException e) {
//                 log.info("重复回调，已忽略：tradeNo={}", tradeNo);
//             }
//         }
//
//         /**
//          * 方案二：Redis 分布式锁
//          */
//         public void handlePaymentNotifyWithLock(String orderId, String tradeNo) {
//             String lockKey = "payment:notify:" + tradeNo;
//             RLock lock = redissonClient.getLock(lockKey);
//
//             if (lock.tryLock()) {
//                 try {
//                     // 双重检查
//                     if (paymentFlowMapper.existsByTradeNo(tradeNo)) {
//                         return;
//                     }
//
//                     // 处理支付逻辑
//                     processPayment(orderId, tradeNo);
//
//                 } finally {
//                     lock.unlock();
//                 }
//             }
//         }
//     }
//
//     /**
//      * 【进阶追问】
//      * Q1: 乐观锁和悲观锁如何选择？
//      * A:
//      *    - 低并发场景：乐观锁（简单高效）
//      *    - 高并发场景：Redis 预扣减 + 异步下单
//      *    - 强一致性要求：分布式锁
//      *
//      * Q2: 幂等性 token 机制了解吗？
//      * A:
//      *    - 提交订单前先获取 token（存 Redis）
//      *    - 提交时携带 token
//      *    - 服务端校验并删除 token（Lua 脚本保证原子性）
//      *    - 重复提交会因 token 不存在而失败
//      *
//      * Q3: 分布式事务如何处理？（如下单扣库存 + 积分）
//      * A:
//      *    - 本地消息表 + 定时任务（最终一致性）
//      *    - RocketMQ 事务消息
//      *    - Seata（重量级，不推荐）
//      */
//
//
//     // =========================================================================
//     // 第八部分：JWT 认证与 ThreadLocal
//     // =========================================================================
//
//     /**
//      * ============================================================================
//      * 【问题 8】用户登录认证流程是什么？JWT Token 如何生成和校验？ThreadLocal 有什么注意事项？
//      * ============================================================================
//      *
//      * 【考察点】
//      * 1. 认证授权机制
//      * 2. JWT 原理
//      * 3. ThreadLocal 使用规范
//      *
//      * 【参考答案】
//      *
//      * 一、登录认证流程：
//      */
//     public void question8_authProcess() {
//         // 流程时序图：
//         /*
//          用户                  后端                   Redis/DB
//           │                    │                      │
//           │──①手机号 + 验证码──>│                      │
//           │                    │──②微信 API 换 openid─>│
//           │                    │<─────────────────────│
//           │                    │                      │
//           │                    │──③查询/创建用户─────>│
//           │                    │                      │
//           │                    │──④生成 JWT Token────>│
//           │<──⑤返回 Token──────│                      │
//           │                    │                      │
//           │──⑥后续请求带 Token─>│                      │
//           │                    │──⑦拦截器校验 Token──>│
//           │                    │──⑧解析 Token 获 userId>│
//           │                    │──⑨存 ThreadLocal───>│
//           │                    │                      │
//           │<──⑩返回业务数据─────│                      │
//          */
//     }
//
//     /**
//      * 二、JWT 工具类实现：
//      */
//     static class JwtUtilImplementation {
//
//         // @Component
//         static class JwtUtil {
//
//             // @Value("${jwt.secret-key}")
//             private String secretKey = "your-secret-key-at-least-256-bits-long";
//
//             // @Value("${jwt.ttl}")
//             private Long ttl = 24 * 60 * 60 * 1000L; // 24 小时
//
//             /**
//              * 生成 JWT Token
//              */
//             public String createToken(Map<String, Object> claims) {
//                 Date now = new Date();
//                 Date expiration = new Date(now.getTime() + ttl);
//
//                 return Jwts.builder()
//                         .setClaims(claims)  // claims.put("userId", 123)
//                         .setIssuedAt(now)
//                         .setExpiration(expiration)
//                         .signWith(SignatureAlgorithm.HS256, secretKey)
//                         .compact();
//             }
//
//             /**
//              * 解析 JWT Token
//              */
//             public Claims parseToken(String token) {
//                 return Jwts.parser()
//                         .setSigningKey(secretKey)
//                         .parseClaimsJws(token)
//                         .getBody();
//             }
//
//             /**
//              * 校验 Token 是否有效
//              */
//             public boolean validateToken(String token) {
//                 try {
//                     Claims claims = parseToken(token);
//                     // 检查是否过期
//                     return !claims.getExpiration().before(new Date());
//                 } catch (Exception e) {
//                     return false;
//                 }
//             }
//         }
//     }
//
//     /**
//      * 三、拦截器实现：
//      */
//     static class JwtTokenInterceptorImpl {
//
//         // @Component
//         static class JwtTokenInterceptor implements HandlerInterceptor {
//
//             // @Autowired
//             // private JwtUtil jwtUtil;
//
//             @Override
//             public boolean preHandle(HttpServletRequest request,
//                                      HttpServletResponse response,
//                                      Object handler) throws Exception {
//
//                 // ① 从请求头获取 Token
//                 String token = request.getHeader("Authorization");
//
//                 if (token == null || token.isEmpty()) {
//                     response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//                     response.setContentType("application/json;charset=UTF-8");
//                     response.getWriter().write("{\"code\":0,\"msg\":\"未登录\"}");
//                     return false;
//                 }
//
//                 // ② 校验 Token
//                 try {
//                     Claims claims = jwtUtil.parseToken(token);
//
//                     // ③ 获取用户 ID
//                     Long userId = Long.valueOf(claims.get("userId").toString());
//
//                     // ④ 存入 ThreadLocal（供后续业务使用）
//                     BaseContext.setCurrentId(userId);
//
//                     // ⑤ 可选：刷新 Token 有效期（续期）
//                     if (shouldRefreshToken(claims)) {
//                         String newToken = refreshToken(claims);
//                         response.setHeader("Authorization", newToken);
//                     }
//
//                     return true;
//
//                 } catch (ExpiredJwtException e) {
//                     response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//                     response.getWriter().write("{\"code\":0,\"msg\":\"Token 已过期\"}");
//                     return false;
//
//                 } catch (Exception e) {
//                     response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
//                     response.getWriter().write("{\"code\":0,\"msg\":\"Token 无效\"}");
//                     return false;
//                 }
//             }
//
//             @Override
//             public void afterCompletion(HttpServletRequest request,
//                                         HttpServletResponse response,
//                                         Object handler,
//                                         Exception ex) throws Exception {
//                 // ⚠️ 重要：清理 ThreadLocal，防止内存泄漏
//                 BaseContext.removeCurrentId();
//             }
//         }
//     }
//
//     /**
//      * 四、ThreadLocal 使用规范：
//      *
//      * 问题 1：内存泄漏
//      * - ThreadLocal 的 Key 是弱引用，Value 是强引用
//      * - 线程复用（线程池）导致 Value 无法回收
//      *
//      * 解决方案：
//      * 1. 必须在 afterCompletion 中调用 remove()
//      * 2. 使用 try-finally 确保清理
//      *
//      * 问题 2：线程池复用
//      * - 子线程无法继承父线程的 ThreadLocal
//      *
//      * 解决方案：
//      * 1. 使用 InheritableThreadLocal（但线程池仍有问题）
//      * 2. 手动传递上下文（推荐）
//      *
//      * 【进阶追问】
//      * Q1: JWT Token 被窃取怎么办？
//      * A:
//      *    - HTTPS 传输（防止中间人攻击）
//      *    - 短有效期（如 2 小时）+ 刷新机制
//      *    - 黑名单机制（注销时加入 Redis 黑名单）
//      *
//      * Q2: 如何实现多端登录互斥？
//      * A:
//      *    - Token 中加入设备标识
//      *    - Redis 存储用户最新的 Token
//      *    - 拦截器校验是否为最新 Token
//      *
//      * Q3: 如果用户密码修改了，如何强制重新登录？
//      * A:
//      *    - 用户表增加 password_version 字段
//      *    - Token 中携带 password_version
//      *    - 校验时对比，不一致则强制登出
//      */
//
//
//     // =========================================================================
//     // 第九部分：WebSocket 实时通信
//     // =========================================================================
//
//     /**
//      * ============================================================================
//      * 【问题 9】WebSocket 在项目中有什么应用？如何实现对来单的实时提醒？
//      * ============================================================================
//      *
//      * 【考察点】
//      * 1. WebSocket 原理
//      * 2. 实时通信场景
//      * 3. 连接管理
//      *
//      * 【参考答案】
//      *
//      * 一、应用场景：
//      *
//      * 1. 商家端来单提醒
//      *    - 用户下单 → 推送消息给商家
//      *    - 播放提示音 + 弹窗
//      *
//      * 2. 订单状态变更通知
//      *    - 商家接单/拒单 → 推送消息给用户
//      *
//      * 3. 配送进度实时更新
//      *    - 骑手位置更新 → 推送给用户
//      *
//      * 二、WebSocket 服务端实现：
//      */
//     static class WebSocketServerImpl {
//
//         // @ServerEndpoint("/ws/{sid}")
//         // @Component
//         static class WebSocketServer {
//
//             private static final Logger log = LoggerFactory.getLogger(WebSocketServer.class);
//
//             // 线程安全的连接集合
//             private static CopyOnWriteArraySet<Session> sessions = new CopyOnWriteArraySet<>();
//
//             /**
//              * 连接建立回调
//              */
//             // @OnOpen
//             public void onOpen(Session session) {
//                 sessions.add(session);
//                 log.info("新连接建立，当前连接数：{}", sessions.size());
//             }
//
//             /**
//              * 连接关闭回调
//              */
//             // @OnClose
//             public void onClose(Session session) {
//                 sessions.remove(session);
//                 log.info("连接关闭，当前连接数：{}", sessions.size());
//             }
//
//             /**
//              * 接收客户端消息
//              */
//             // @OnMessage
//             public void onMessage(String message, Session session) {
//                 log.info("收到客户端消息：{}", message);
//             }
//
//             /**
//              * 连接错误回调
//              */
//             // @OnError
//             public void onError(Session session, Throwable error) {
//                 log.error("WebSocket 错误", error);
//                 sessions.remove(session);
//             }
//
//             /**
//              * 群发消息（推送给所有商家）
//              */
//             public void sendToAllClient(String message) {
//                 for (Session session : sessions) {
//                     try {
//                         session.getBasicRemote().sendText(message);
//                     } catch (IOException e) {
//                         log.error("发送消息失败", e);
//                         sessions.remove(session);
//                     }
//                 }
//             }
//
//             /**
//              * 发送给指定用户（需要维护 sessionId 和 userId 的映射）
//              */
//             private static Map<Long, Session> userSessionMap = new ConcurrentHashMap<>();
//
//             public void sendToOneUser(Long userId, String message) {
//                 Session session = userSessionMap.get(userId);
//                 if (session != null && session.isOpen()) {
//                     try {
//                         session.getBasicRemote().sendText(message);
//                     } catch (IOException e) {
//                         log.error("发送消息失败", e);
//                     }
//                 }
//             }
//         }
//     }
//
//     /**
//      * 三、业务层调用：
//      */
//     static class BusinessUsage {
//
//         // @Service
//         static class OrderServiceImpl {
//
//             // @Autowired
//             // private WebSocketServer webSocketServer;
//
//             // @Transactional
//             public Orders submit(OrdersSubmitDTO dto) {
//                 // ... 创建订单逻辑
//
//                 // 推送消息给商家
//                 Map<String, Object> msg = new HashMap<>();
//                 msg.put("type", "NEW_ORDER");
//                 msg.put("orderId", order.getId().toString());
//                 msg.put("orderNumber", order.getNumber());
//                 msg.put("amount", order.getAmount());
//                 msg.put("message", "您有新的订单");
//
//                 webSocketServer.sendToAllClient(JSON.toJSONString(msg));
//
//                 return order;
//             }
//         }
//     }
//
//     /**
//      * 四、前端接收：
//      */
//     static class FrontendCode {
//         String jsCode = """
//             // 建立 WebSocket 连接
//             const ws = new WebSocket('ws://localhost:8080/ws/1');
//
//             // 连接打开
//             ws.onopen = () => {
//                 console.log('WebSocket 连接成功');
//             };
//
//             // 接收消息
//             ws.onmessage = (event) => {
//                 const data = JSON.parse(event.data);
//
//                 if (data.type === 'NEW_ORDER') {
//                     // 播放提示音
//                     playSound();
//
//                     // 显示弹窗
//                     showNotification('新订单通知', data.message);
//
//                     // 刷新订单列表
//                     refreshOrderList();
//                 }
//             };
//
//             // 连接关闭
//             ws.onclose = () => {
//                 console.log('WebSocket 连接关闭');
//                 // 尝试重连
//                 setTimeout(() => connectWebSocket(), 3000);
//             };
//
//             // 连接错误
//             ws.onerror = (error) => {
//                 console.error('WebSocket 错误', error);
//             };
//
//             // 心跳检测（防止连接假死）
//             setInterval(() => {
//                 if (ws.readyState === WebSocket.OPEN) {
//                     ws.send(JSON.stringify({type: 'PING'}));
//                 }
//             }, 30000); // 每 30 秒发送一次
//             """;
//     }
//
//     /**
//      * 【进阶追问】
//      * Q1: WebSocket 和轮询、长轮询有什么区别？
//      * A:
//      *    - 轮询：每隔 n 秒请求一次（浪费资源、实时性差）
//      *    - 长轮询：服务端挂起连接直到有数据（折中方案）
//      *    - WebSocket：全双工通信（最优，但需服务端支持）
//      *
//      * Q2: 集群环境下如何推送？
//      * A:
//      *    - 问题：用户连接在 A 服务器，订单在 B 服务器创建
//      *    - 方案 1: Redis Pub/Sub（广播消息）
//      *    - 方案 2: MQ 广播（RabbitMQ Fanout Exchange）
//      *    - 方案 3: 专门的消息推送服务
//      *
//      * Q3: 如何处理断线重连？
//      * A:
//      *    - 前端：setTimeout 定时重连（指数退避）
//      *    - 服务端：心跳检测 + 超时断开
//      *    - 消息补偿：重连后拉取离线消息
//      */
//
//
//     // =========================================================================
//     // 第十部分：数据库优化与分库分表
//     // =========================================================================
//
//     /**
//      * ============================================================================
//      * 【问题 10】如果订单表数据量过大（千万级），如何优化？有哪些分库分表方案？
//      * ============================================================================
//      *
//      * 【考察点】
//      * 1. 数据库优化思路
//      * 2. 分库分表策略
//      * 3. 架构演进能力
//      *
//      * 【参考答案】
//      *
//      * 一、优化层次（由浅入深）：
//      *
//      * Level 1: SQL 优化（成本最低）
//      * Level 2: 索引优化（效果明显）
//      * Level 3: 读写分离（架构升级）
//      * Level 4: 冷热分离（数据归档）
//      * Level 5: 分库分表（终极方案）
//      *
//      * 二、索引优化示例：
//      */
//     static class IndexOptimization {
//         String indexDDL = """
//             -- 原始表（无索引）
//             CREATE TABLE orders (
//               id BIGINT PRIMARY KEY,
//               user_id BIGINT,
//               status INT,
//               order_time DATETIME,
//               ...
//             );
//
//             -- 添加索引
//             -- 1. 用户订单查询优化
//             CREATE INDEX idx_user_order_time ON orders(user_id, order_time);
//             -- 覆盖索引：SELECT id, user_id, order_time FROM orders WHERE user_id=?
//
//             -- 2. 订单状态统计优化
//             CREATE INDEX idx_status_createtime ON orders(status, order_time);
//             -- 用于：SELECT COUNT(*) FROM orders WHERE status=5 AND order_time>=?
//
//             -- 3. 订单号查询（主键已是最优）
//             -- PRIMARY KEY (id)
//
//             -- 4. 手机号搜索优化
//             CREATE INDEX idx_phone ON orders(phone);
//             """;
//
//         /**
//          * 索引原则：
//          * 1. 最左前缀原则：联合索引 (a,b,c) → 查询条件必须从 a 开始
//          * 2. 覆盖索引：查询字段都在索引中，无需回表
//          * 3. 避免过度索引：影响写入性能
//          */
//     }
//
//     /**
//      * 三、冷热数据分离：
//      */
//     static class HotColdSeparation {
//         String strategy = """
//             -- 热数据表（近 3 个月订单）
//             CREATE TABLE orders_hot LIKE orders;
//
//             -- 冷数据表（历史订单）
//             CREATE TABLE orders_cold LIKE orders;
//
//             -- 定时任务迁移数据（每天凌晨 2 点）
//             @Scheduled(cron = "0 0 2 * * ?")
//             public void migrateColdData() {
//                 LocalDateTime expireTime = LocalDateTime.now().minusMonths(3);
//
//                 // ① 迁移到历史表
//                 String sql = \"\"\"
//                     INSERT INTO orders_cold
//                     SELECT * FROM orders
//                     WHERE order_time < ? AND status IN (5, 6)
//                 \"\"\";
//                 jdbcTemplate.execute(sql, expireTime);
//
//                 // ② 删除原表数据
//                 String deleteSql = \"\"\"
//                     DELETE FROM orders
//                     WHERE order_time < ? AND status IN (5, 6)
//                 \"\"\";
//                 jdbcTemplate.execute(deleteSql, expireTime);
//             }
//
//             -- 查询路由：
//             -- 近期订单：SELECT * FROM orders_hot
//             -- 历史订单：SELECT * FROM orders_cold
//             """;
//     }
//
//     /**
//      * 四、水平分表方案：
//      *
//      * 方案一：按时间分表（适合归档场景）
//      */
//     static class TimeBasedSharding {
//         String tableDesign = """
//             -- 按月分表
//             orders_202501  -- 2025 年 1 月订单
//             orders_202502  -- 2025 年 2 月订单
//             orders_202503  -- 2025 年 3 月订单
//             ...
//
//             -- 路由规则：根据订单时间确定表名
//             public String getTableName(LocalDateTime orderTime) {
//                 String suffix = DateTimeFormatter.ofPattern("yyyyMM")
//                     .format(orderTime);
//                 return "orders_" + suffix;
//             }
//
//             -- 优点：
//             -- 1. 扩容简单（新建下月表）
//             -- 2. 归档方便（直接 DROP 旧表）
//             --
//             -- 缺点：
//             -- 1. 跨月查询复杂（UNION ALL）
//             -- 2. 表数量持续增长
//             """;
//     }
//
//     /**
//      * 方案二：按用户 ID 哈希分表（适合均匀分布）
//      */
//     static class HashBasedSharding {
//         String tableDesign = """
//             -- 按用户 ID 取模分 10 个表
//             orders_0  -- user_id % 10 = 0 的用户订单
//             orders_1  -- user_id % 10 = 1 的用户订单
//             ...
//             orders_9  -- user_id % 10 = 9 的用户订单
//
//             -- 路由规则：根据用户 ID 计算表名
//             public String getTableName(Long userId) {
//                 int index = Math.abs(userId.hashCode()) % 10;
//                 return "orders_" + index;
//             }
//
//             -- SQL 示例
//             -- 插入：INSERT INTO orders_3 (...) VALUES (...)
//             -- 查询：SELECT * FROM orders_3 WHERE user_id = ?
//
//             -- 优点：
//             -- 1. 数据均匀分布
//             -- 2. 表数量固定（不会无限增长）
//             -- 3. 单用户查询高效（直接定位到表）
//             --
//             -- 缺点：
//             -- 1. 扩容困难（从 10 表扩到 20 表需数据迁移）
//             -- 2. 跨用户统计复杂（需 UNION 所有表）
//             """;
//
//         /**
//          * ShardingSphere-JDBC 配置示例（推荐）
//          */
//         String shardingSphereConfig = """
//             # application.yml 配置
//             spring:
//               shardingsphere:
//                 datasource:
//                   names: ds
//                   ds:
//                     type: com.zaxxer.hikari.HikariDataSource
//                     driver-class-name: com.mysql.cj.jdbc.Driver
//                     jdbc-url: jdbc:mysql://localhost:3306/eating?useSSL=false
//
//                 rules:
//                   sharding:
//                     tables:
//                       orders:
//                         actual-data-nodes: ds.orders_$->{0..9}
//                         table-strategy:
//                           standard:
//                             sharding-column: user_id
//                             sharding-algorithm-name: hash-mod
//                             # 精确分片（= 查询）
//                             sharding-algorithm-expression: orders_$->{user_id % 10}
//
//                         key-generate-strategy:
//                           column: id
//                           key-generator-name: snowflake
//
//                     sharding-algorithms:
//                       hash-mod:
//                         type: CLASS_BASED
//                         props:
//                           strategy: STANDARD
//                           algorithm-class: com.linser.sharding.UserIdModAlgorithm
//
//                     key-generators:
//                       snowflake:
//                         type: SNOWFLAKE
//                         props:
//                           worker-id: 1
//                           max-vibration-offset: 4096
//             """;
//
//         /**
//          * 自定义分片算法实现
//          */
//         // public class UserIdModAlgorithm implements PreciseShardingAlgorithm<Long> {
//         //     @Override
//         //     public String doSharding(Collection<String> availableTargetNames,
//         //                             PreciseShardingValue<Long> shardingValue) {
//         //         Long userId = shardingValue.getValue();
//         //         int index = Math.abs(userId.hashCode()) % 10;
//         //
//         //         for (String tableName : availableTargetNames) {
//         //             if (tableName.endsWith("_" + index)) {
//         //                 return tableName;
//         //             }
//         //         }
//         //
//         //         throw new IllegalArgumentException("未找到匹配的分片表");
//         //     }
//         // }
//     }
//
//     /**
//      * 五、分库分表后的挑战与解决方案：
//      */
//     static class ShardingChallenges {
//
//         /**
//          * 挑战 1：分布式 ID 生成
//          *
//          * 问题：分表后主键不能再用自增 ID（会重复）
//          *
//          * 解决方案：雪花算法（Snowflake）
//          */
//         static class SnowflakeIdGenerator {
//             String structure = """
//                 雪花算法结构（64 位）：
//                 ┌────┬─────────────┬──────────────┬──────────────┐
//                 │ 0  │  时间戳 41 位  │  机器 ID 10 位  │  序列号 12 位   │
//                 └────┴─────────────┴──────────────┴──────────────┘
//                    │        │             │              │
//                    │        │             │              └─ 同一毫秒内的序号（0-4095）
//                    │        │             └─ 分布式机器标识（1024 台机器）
//                    │        └─ 可用 69 年（(1L << 41) / (1000*60*60*24*365)）
//                    └─ 符号位（始终为 0）
//
//                 示例 ID：789604985654321152
//                 """;
//
//             // 使用 MyBatis Plus 的雪花算法
//             /*
//             @TableId(type = IdType.ASSIGN_ID)  // 雪花算法
//             private Long id;
//             */
//         }
//
//         /**
//          * 挑战 2：跨分片查询
//          *
//          * 场景：管理员要查询所有已完成订单（不涉及 user_id）
//          *
//          * 问题：需要 UNION ALL 所有分片表
//          */
//         String crossShardQuery = """
//             -- ❌ 性能灾难：全表扫描
//             SELECT * FROM orders_0 WHERE status = 5
//             UNION ALL
//             SELECT * FROM orders_1 WHERE status = 5
//             UNION ALL
//             ...
//             SELECT * FROM orders_9 WHERE status = 5
//
//             -- ✅ 解决方案 1：建立映射表（user_id → order_id）
//             CREATE TABLE order_mapping (
//               order_id BIGINT PRIMARY KEY,
//               user_id BIGINT NOT NULL,
//               shard_table VARCHAR(50) NOT NULL
//             );
//
//             -- 先查映射表，再定位到具体分片
//             SELECT shard_table FROM order_mapping
//             WHERE user_id = ? AND status = 5;
//
//             -- ✅ 解决方案 2：ES/ClickHouse 专门处理复杂查询
//             -- 订单数据同步到 Elasticsearch
//             -- 统计查询走 ES，点查走 MySQL 分片
//             """;
//
//         /**
//          * 挑战 3：数据扩容迁移
//          *
//          * 场景：从 10 张表扩容到 20 张表
//          *
//          * 方案一：停机迁移（简单但影响业务）
//          */
//         String migrationPlan1 = """
//             步骤：
//             1. 停止应用（挂维护页面）
//             2. 导出所有旧表数据
//             3. 按照新规则（user_id % 20）重新计算
//             4. 导入到新表
//             5. 修改配置，重启应用
//             6. 验证数据一致性
//
//             缺点：停机时间长（百万数据可能需要数小时）
//             """;
//
//         /**
//          * 方案二：双写迁移（不停机，推荐）
//          */
//         String migrationPlan2 = """
//             阶段 1：双写阶段
//             - 新订单同时写入旧表和新表
//             - 旧表：user_id % 10
//             - 新表：user_id % 20
//
//             阶段 2：历史数据迁移
//             - 后台任务逐步同步历史订单到新表
//             - 增量同步（通过 binlog 或定时任务）
//
//             阶段 3：读切换
//             - 灰度切换读请求到新表
//             - 先切 10% 用户 → 50% → 100%
//
//             阶段 4：清理旧表
//             - 验证数据一致性
//             - 删除旧表
//
//             优点：业务无感知
//             缺点：实现复杂，需保证数据一致性
//             """;
//     }
//
//     /**
//      * 【进阶追问】
//      * Q1: 什么时候考虑分库分表？
//      * A:
//      *    - 单表数据量 > 1000 万行
//      *    - 单库数据量 > 50GB
//      *    - QPS > 5000（读写分离无法解决）
//      *    - 先尝试索引优化、冷热分离等轻量级方案
//      *
//      * Q2: 分库 vs 分表如何选择？
//      * A:
//      *    - 分库：数据分布到不同数据库实例（解决连接数瓶颈）
//      *    - 分表：同一数据库内拆分表（解决单表过大）
//      *    - 通常组合使用：分库 + 分表
//      *
//      * Q3: 分片键（Sharding Key）如何选择？
//      * A:
//      *    - 原则 1：查询频率最高的字段（如 user_id）
//      *    - 原则 2：数据分布均匀的字段
//      *    - 原则 3：避免范围查询（如 order_time）
//      *    - 常见选择：用户 ID、订单 ID、地区 ID
//      *
//      * Q4: 分库分表后如何做全局唯一索引？
//      * A:
//      *    - 方案 1：独立唯一 ID 表（性能瓶颈）
//      *    - 方案 2：雪花算法（推荐）
//      *    - 方案 3：Redis INCR（需考虑持久化）
//      */
//
//
//     // =========================================================================
//     // 第十一部分：真实场景综合题
//     // =========================================================================
//
//     /**
//      * ============================================================================
//      * 【问题 11】用户投诉说订单支付成功了，但商家端一直显示"待付款"，可能是什么原因？如何排查？
//      * ============================================================================
//      *
//      * 【考察点】
//      * 1. 问题排查能力
//      * 2. 系统架构理解
//      * 3. 异常场景处理
//      *
//      * 【参考答案】
//      *
//      * 一、问题定位流程图：
//      *
//      *           用户反馈
//      *               │
//      *               ▼
//      *      ┌────────────────┐
//      *      │ 核实支付状态   │
//      *      └───────┬────────┘
//      *              │
//      *       ┌──────┴──────┐
//      *       │             │
//      *   微信已扣款    微信未扣款
//      *       │             │
//      *       ▼             ▼
//      *  ┌─────────┐   ┌──────────┐
//      *  │查支付流水│   │引导重试  │
//      *  └────┬────┘   └──────────┘
//      *       │
//      *   ┌───┴───┐
//      *   │       │
//      * 有流水   无流水
//      *   │       │
//      *   ▼       ▼
//      * ┌─────┐ ┌──────────┐
//      * │查原因│ │查回调日志│
//      * └─────┘ └──────────┘
//      *
//      * 二、可能原因及排查步骤：
//      */
//     static class PaymentIssueTroubleshooting {
//
//         /**
//          * 原因 1：微信支付回调未收到
//          */
//         static class Reason1_CallbackNotReceived {
//             String possibleCauses = """
//                 可能原因：
//                 1. 网络问题（微信服务器无法访问回调地址）
//                 2. 防火墙拦截
//                 3. 回调 URL 配置错误
//                 4. 服务宕机
//
//                 排查步骤：
//                 1. 检查 Nginx 日志：tail -f /var/log/nginx/access.log
//                 2. 检查应用日志：grep "notify" logs/app.log
//                 3. 登录微信支付商户平台 → 交易中心 → 查看回调记录
//                 4. 手动触发回调测试
//
//                 解决方案：
//                 1. 检查回调 URL 是否公网可访问
//                 2. 添加白名单（微信支付 IP 段）
//                 3. 配置主动查询补偿（见原因 3）
//                 """;
//         }
//
//         /**
//          * 原因 2：回调处理失败（幂等性校验）
//          */
//         static class Reason2_IdempotencyFailure {
//             String possibleCauses = """
//                 可能原因：
//                 1. 重复回调被拒绝（之前已处理）
//                 2. 签名验证失败
//                 3. 参数解析异常
//                 4. 数据库更新失败（死锁、超时）
//
//                 排查步骤：
//                 1. 查看回调日志（包含请求体和响应）
//                 2. 检查签名密钥是否正确
//                 3. 检查数据库连接池状态
//                 4. 查看是否有 DuplicateKeyException
//
//                 日志示例：
//                 [ERROR] 订单回调失败 - tradeNo: WX20250101123456
//                 Exception: org.springframework.dao.DuplicateKeyException
//                 Message: Duplicate entry 'WX20250101123456' for key 'uk_trade_no'
//
//                 这表示订单已处理过，是正常现象
//                 """;
//         }
//
//         /**
//          * 原因 3：掉单（最严重）
//          *
//          * 定义：用户已支付，但系统未收到回调，订单状态未更新
//          */
//         static class Reason3_OrphanOrder {
//             String detectionAndFix = """
//                 检测机制：
//                 1. 定时任务扫描（每 5 分钟）
//                    - 查询"待付款"超过 10 分钟的订单
//                    - 主动调用微信查询接口
//                    - 如果微信返回"已支付" → 更新订单状态
//
//                 代码实现：
//                 @Scheduled(cron = "0 */5 * * * ?")
//                 public void checkOrphanOrders() {
//                     LocalDateTime expireTime = LocalDateTime.now().minusMinutes(10);
//
//                     Map<String, Object> params = new HashMap<>();
//                     params.put("status", Orders.PENDING_PAYMENT);
//                     params.put("endTime", expireTime);
//
//                     List<Orders> pendingOrders = ordersMapper.selectByMap(params);
//
//                     for (Orders order : pendingOrders) {
//                         try {
//                             // 调用微信查询接口
//                             Map<String, String> result = wxPayService.queryOrder(order.getNumber());
//
//                             if ("SUCCESS".equals(result.get("trade_state"))) {
//                                 log.info("发现掉单，开始补偿：orderId={}", order.getId());
//
//                                 // 更新订单状态
//                                 Orders updateOrder = Orders.builder()
//                                     .id(order.getId())
//                                     .payStatus(Orders.PAID)
//                                     .status(Orders.TO_BE_CONFIRMED)
//                                     .checkoutTime(LocalDateTime.now())
//                                     .build();
//                                 ordersMapper.update(updateOrder);
//
//                                 // 记录补偿日志
//                                 compensationLogMapper.insert(...);
//                             }
//
//                         } catch (Exception e) {
//                             log.error("查询微信订单失败：orderId=" + order.getId(), e);
//                         }
//                     }
//                 }
//
//                 预防措施：
//                 1. 支付成功后，前端主动查询一次订单状态
//                 2. 增加监控告警（掉单率超过阈值）
//                 3. 对账系统（每天凌晨核对微信账单）
//                 """;
//         }
//
//         /**
//          * 原因 4：WebSocket 推送失败
//          */
//         static class Reason4_PushFailed {
//             String scenario = """
//                 场景：订单状态已更新，但商家端没收到通知
//
//             可能原因：
//             1. WebSocket 连接断开
//             2. 商家不在线
//             3. 消息队列堵塞
//
//             解决方案：
//             1. 前端重连机制（指数退避）
//             2. 心跳检测（30 秒一次 PING-PONG）
//             3. 兜底方案：商家端轮询（每 30 秒刷新一次）
//             4. 短信通知（重要订单）
//             """;
//         }
//     }
//
//     /**
//      * 三、完整排查 SOP（标准作业程序）：
//      */
//     public void question11_troubleshootingSOP() {
//         System.out.println("=== 订单支付异常排查流程 ===\n");
//
//         // Step 1: 收集信息
//         System.out.println("Step 1: 收集信息");
//         System.out.println("- 订单号：NO.20250101123456");
//         System.out.println("- 用户手机号：138****1234");
//         System.out.println("- 支付时间：2025-01-01 12:34:56");
//         System.out.println("- 支付金额：¥58.00");
//         System.out.println("- 支付方式：微信支付\n");
//
//         // Step 2: 核实支付状态
//         System.out.println("Step 2: 核实支付状态");
//         System.out.println("- 查询微信支付商户平台");
//         System.out.println("- 查询银行扣款短信/APP 通知");
//         System.out.println("- 查询订单当前状态\n");
//
//         // Step 3: 查询支付流水
//         System.out.println("Step 3: 查询支付流水表");
//         System.out.println("- SELECT * FROM payment_flow WHERE order_id = ?");
//         System.out.println("- 如果有记录 → 支付已处理，检查是否推送失败");
//         System.out.println("- 如果无记录 → 掉单，执行补偿\n");
//
//         // Step 4: 查看回调日志
//         System.out.println("Step 4: 查看应用日志");
//         System.out.println("- tail -f logs/app.log | grep 'WX20250101123456'");
//         System.out.println("- 查找是否有回调处理记录\n");
//
//         // Step 5: 手动补偿
//         System.out.println("Step 5: 手动补偿（如确认掉单）");
//         System.out.println("- 调用微信查询接口核实");
//         System.out.println("- 手动更新订单状态");
//         System.out.println("- 记录补偿日志\n");
//
//         // Step 6: 根因分析
//         System.out.println("Step 6: 根因分析（事后复盘）");
//         System.out.println("- 为什么回调没收到？");
//         System.out.println("- 为什么定时任务没检测到？");
//         System.out.println("- 是否需要优化监控告警？");
//     }
//
//     /**
//      * 【进阶追问】
//      * Q1: 如何设计一个高可用的支付系统？
//      * A:
//      *    - 多层保障：回调 + 定时任务 + 主动查询
//      *    - 幂等性：防止重复扣款/重复发货
//      *    - 对账系统：每天核对三方支付账单
//      *    - 监控告警：异常实时通知
//      *    - 降级方案：支付失败引导线下转账
//      *
//      * Q2: 如果微信查询接口也返回"未支付"怎么办？
//      * A:
//      *    - 可能是延迟（微信侧未同步）
//      *    - 等待 5 分钟后再次查询
//      *    - 联系微信技术支持
//      *    - 引导用户提供支付凭证申请退款
//      *
//      * Q3: 对账系统如何实现？
//      * A:
//      *    - T+1 下载微信账单文件（CSV 格式）
//      *    - 解析账单，与本地订单比对
//      *    - 差异订单标记（长款/短款）
//      *    - 自动生成调账分录
//      */
//
//
//     // =========================================================================
//     // 第十二部分：项目难点与亮点总结
//     // =========================================================================
//
//     /**
//      * ============================================================================
//      * 【问题 12】这个项目你遇到的最大技术难点是什么？你是如何解决的？
//      * ============================================================================
//      *
//      * 【考察点】
//      * 1. 问题解决能力
//      * 2. 技术深度
//      * 3. 总结反思能力
//      *
//      * 【满分回答模板】
//      *
//      * 我遇到最大的技术难点是：**高并发场景下的订单超卖问题**
//      *
//      * 背景：
//      * 有一次促销活动，某款特价菜品预计供应 100 份，但在活动开始的瞬间
//      * 涌入了 500+ 用户同时下单，导致出现了超卖现象（库存变成负数）。
//      *
//      * 问题分析：
//      * 原始代码是先查询库存，再判断是否足够，最后扣减。这个流程在并发
//      * 场景下存在竞态条件，多个线程可能同时通过库存检查。
//      *
//      * 解决方案对比：
//      * 1. 数据库悲观锁（SELECT ... FOR UPDATE）
//      *    - 缺点：性能太差，串行化执行
//      *
//      * 2. 数据库乐观锁（version 字段）
//      *    - 实现简单，但高并发下失败率高
//      *
//      * 3. Redis 预扣减库存（最终方案）
//      *    - 利用 Lua 脚本保证原子性
//      *    - 性能提升 10 倍 +
//      *
//      * 实施效果：
//      * - 活动期间零超卖
//      * - 下单接口 TP99 从 500ms 降到 50ms
//      * - 支撑了 10 倍于平时的流量
//      *
//      * 经验总结：
//      * 高并发问题要用缓存解决，数据库只负责持久化。
//      */
//     static class TechnicalChallengeExample {
//
//         /**
//          难点 1：分布式环境下的定时任务重复执行
//          */
//         static class Challenge1_DistributedTask {
//             String description = """
//                 问题：
//                 超时订单取消任务部署了 3 台服务器，导致同一订单被取消 3 次。
//
//                 虽然代码有幂等性保护（status 检查），但浪费了资源。
//
//                 解决方案：
//                 1. 数据库乐观锁
//                    UPDATE orders SET status=6 WHERE id=? AND status=1
//                    只有一台机器能成功
//
//                 2. Redis 分布式锁（更优雅）
//                    @Scheduled(cron = "0 * * * * ?")
//                    public void processTimeoutOrders() {
//                        String lockKey = "task:order:timeout";
//                        RLock lock = redissonClient.getLock(lockKey);
//
//                        if (lock.tryLock(0, 10, TimeUnit.SECONDS)) {
//                            try {
//                                // 执行业务逻辑
//                                cancelTimeoutOrders();
//                            } finally {
//                                lock.unlock();
//                            }
//                        } else {
//                            log.info("其他节点正在执行，跳过");
//                        }
//                    }
//
//                 3. XXL-JOB（生产环境推荐）
//                    - 任务调度平台
//                    - 支持分片广播、故障转移
//                    - 可视化监控
//                 """;
//         }
//
//         /**
//          难点 2：复杂报表查询性能优化
//          */
//         static class Challenge2_ReportOptimization {
//             String description = """
//                 问题：
//                 月度营业额报表查询需要 5-8 秒（涉及百万级订单数据聚合）。
//
//                 原始 SQL：
//                 SELECT DATE(order_time), SUM(amount)
//                 FROM orders
//                 WHERE status=5
//                   AND order_time BETWEEN ? AND ?
//                 GROUP BY DATE(order_time)
//
//                 优化过程：
//
//                 第一轮：加索引
//                 CREATE INDEX idx_status_time ON orders(status, order_time);
//                 效果：提升到 3 秒（覆盖索引）
//
//                 第二轮：预计算
//                 创建汇总表 daily_turnover
//                 定时任务每小时统计一次
//                 查询改为：SELECT * FROM daily_turnover WHERE date BETWEEN ? AND ?
//                 效果：100ms 以内
//
//                 第三轮：冷热分离
//                 热数据（近 3 个月）存 MySQL
//                 冷数据（历史）归档到 ClickHouse
//                 效果：综合查询 50ms
//
//                 经验：
//                 复杂统计查询不要直接查原始数据，要用空间换时间。
//                 """;
//         }
//
//         /**
//          难点 3：WebSocket 连接不稳定
//          */
//         static class Challenge3_WebSocketStability {
//             String description = """
//                 问题：
//                 商家反馈经常收不到来单提醒，需要手动刷新。
//
//                 原因分析：
//                 1. 移动端网络切换（WiFi → 4G）导致连接断开
//                 2. 长时间无消息，连接被防火墙超时回收
//                 3. 服务端重启，内存中的 Session 丢失
//
//                 解决方案：
//
//                 1. 心跳检测
//                    客户端每 30 秒发送 PING
//                    服务端回复 PONG
//                    超时 90 秒无响应则断开
//
//                 2. 断线重连
//                    前端监听 onclose 事件
//                    指数退避策略重连（1s, 2s, 4s, 8s...）
//                    最多重试 10 次
//
//                 3. 消息补偿
//                    重连成功后，主动拉取离线消息
//                    POST /api/order/unread-count
//
//                 4. 兜底方案
//                    如果 WebSocket 不可用，降级为轮询
//                    每 30 秒请求一次订单列表
//
//                 实施效果：
//                 消息到达率从 70% 提升到 99.5%
//                 """;
//         }
//     }
//
//     /**
//      * 【项目亮点总结】
//      *
//      * 亮点 1：完整的业务闭环
//      * - C 端用户下单 → 支付 → 查看订单
//      * - B 端商家接单 → 派送 → 完成
//      * - 完整的状态流转和异常处理
//      *
//      * 亮点 2：高并发场景优化
//      * - Redis 缓存热点数据（菜品分类、套餐列表）
//      * - 库存预扣减防止超卖
//      * - 数据库连接池优化（HikariCP）
//      *
//      * 亮点 3：数据安全与一致性
//      * - JWT 认证 + ThreadLocal 上下文
//      * - 事务控制保证数据一致性
//      * - 幂等性设计防止重复提交
//      *
//      * 亮点 4：实时监控与通知
//      * - WebSocket 实时推送
//      * - 定时任务处理异常订单
//      * - 掉单补偿机制
//      *
//      * 亮点 5：可扩展的架构设计
//      * - 分层架构（Controller → Service → Mapper）
//      * - 多模块 Maven 工程
//      * - 预留分库分表接口
//      */
//
//
//     // =========================================================================
//     // 第十三部分：职业发展与学习建议
//     // =========================================================================
//
//     /**
//      * ============================================================================
//      * 【问题 13】通过这个项目，你学到了什么？有什么成长？
//      * ============================================================================
//      *
//      * 【考察点】
//      * 1. 学习能力
//      * 2. 总结反思
//      * 3. 职业规划
//      *
//      * 【参考答案】
//      *
//      * 通过这个项目，我在技术和业务层面都有很大的成长：
//      *
//      * 技术层面：
//      * 1. 深入理解了 Spring Boot 的企业级开发模式
//      *    - 自动配置原理
//      *    - Starter 机制
//      *    - Actuator 监控
//      *
//      * 2. 掌握了 MyBatis 的高级用法
//      *    - 动态 SQL 编写
//      *    - 一对多结果映射
//      *    - 分页插件原理
//      *
//      * 3. 学会了分布式系统的常见问题及解决方案
//      *    - 分布式锁（Redisson）
//      *    - 幂等性设计
//      *    - 最终一致性
//      *
//      * 4. 提升了性能优化能力
//      *    - SQL 执行计划分析
//      *    - 慢查询日志定位
//      *    - 索引优化策略
//      *
//      * 业务层面：
//      * 1. 理解了外卖行业的完整业务流程
//      * 2. 学会了从用户视角思考产品设计
//      * 3. 培养了 AB 测试和数据驱动的思维
//      *
//      * 软技能：
//      * 1. 需求分析和拆解能力
//      * 2. 技术方案选型和权衡
//      * 3. 团队协作和代码 Review
//      *
//      * 未来规划：
//      * 短期：深入学习微服务架构（Spring Cloud Alibaba）
//      * 中期：掌握云原生技术（Docker、K8s、Service Mesh）
//      * 长期：成为全栈工程师，具备架构设计能力
//      */
//
//
//     // =========================================================================
//     // 第十四部分：手写代码题（高频考点）
//     // =========================================================================
//
//     /**
//      * ============================================================================
//      * 【问题 14】手写代码：实现一个通用的分页查询方法
//      * ============================================================================
//      */
//     static class PaginationExample {
//
//         /**
//          * PageResult 分页结果封装
//          */
//         // 已在项目中定义
//         /*
//         @Data
//         @NoArgsConstructor
//         @AllArgsConstructor
//         public class PageResult<T> {
//             private long total;        // 总记录数
//             private List<T> records;   // 当前页数据
//
//             public static <T> PageResult<T> empty() {
//                 return new PageResult<>(0, Collections.emptyList());
//             }
//         }
//         */
//
//         /**
//          * 通用分页查询方法（Service 层）
//          */
//         public PageResult<DishVO> pageQueryDishes(DishPageQueryDTO dto) {
//             // ① 设置分页参数（假设使用 PageHelper）
//             int pageNum = dto.getPageNum();  // 当前页
//             int pageSize = dto.getPageSize(); // 每页大小
//
//             PageHelper.startPage(pageNum, pageSize);
//
//             // ② 执行查询
//             List<Dish> dishList = dishMapper.pageQuery(dto);
//
//             // ③ 获取总记录数
//             PageInfo<Dish> pageInfo = new PageInfo<>(dishList);
//             long total = pageInfo.getTotal();
//
//             // ④ 数据转换（Entity → VO）
//             List<DishVO> voList = dishList.stream()
//                     .map(dish -> {
//                         DishVO vo = new DishVO();
//                         BeanUtils.copyProperties(dish, vo);
//                         return vo;
//                     })
//                     .collect(Collectors.toList());
//
//             // ⑤ 返回分页结果
//             return new PageResult<>(total, voList);
//         }
//
//         /**
//          * 不使用 PageHelper 的手动分页实现
//          */
//         public PageResult<DishVO> pageQueryManual(DishPageQueryDTO dto) {
//             // ① 查询总记录数
//             long total = dishMapper.countByCondition(dto);
//
//             if (total == 0) {
//                 return PageResult.empty();
//             }
//
//             // ② 计算偏移量
//             int offset = (dto.getPageNum() - 1) * dto.getPageSize();
//             dto.setOffset(offset);
//
//             // ③ 查询当前页数据
//             List<Dish> dishList = dishMapper.listByCondition(dto);
//
//             // ④ 数据转换
//             List<DishVO> voList = dishList.stream()
//                     .map(this::convertToVO)
//                     .collect(Collectors.toList());
//
//             return new PageResult<>(total, voList);
//         }
//
//         /**
//          * MyBatis XML 配置（手动分页 SQL）
//          */
//         String mapperXml = """
//             <!-- 条件查询总数 -->
//             <select id="countByCondition" resultType="long">
//                 SELECT COUNT(*) FROM dish
//                 <where>
//                     <if test="name != null and name != ''">
//                         AND name LIKE CONCAT('%', #{name}, '%')
//                     </if>
//                     <if test="categoryId != null">
//                         AND category_id = #{categoryId}
//                     </if>
//                     <if test="status != null">
//                         AND status = #{status}
//                     </if>
//                 </where>
//             </select>
//
//             <!-- 分页查询列表 -->
//             <select id="listByCondition" resultType="com.linser.entity.Dish">
//                 SELECT * FROM dish
//                 <where>
//                     <if test="name != null and name != ''">
//                         AND name LIKE CONCAT('%', #{name}, '%')
//                     </if>
//                     <if test="categoryId != null">
//                         AND category_id = #{categoryId}
//                     </if>
//                     <if test="status != null">
//                         AND status = #{status}
//                     </if>
//                 </where>
//                 ORDER BY create_time DESC
//                 LIMIT #{offset}, #{pageSize}
//             </select>
//             """;
//     }
//
//     /**
//      * ============================================================================
//      * 【问题 15】手写代码：实现一个简单的 Redis 缓存注解
//      * ============================================================================
//      */
//     static class RedisCacheAnnotation {
//
//         /**
//          * 自定义注解
//          */
//         /*
//         @Target(ElementType.METHOD)
//         @Retention(RetentionPolicy.RUNTIME)
//         public @interface Cacheable {
//             String key();           // 缓存 Key（支持 SpEL）
//             long expire();          // 过期时间（秒）
//             TimeUnit timeUnit() default TimeUnit.SECONDS;
//         }
//         */
//
//         /**
//          * AOP 切面实现
//          */
//         /*
//         @Aspect
//         @Component
//         public class CacheAspect {
//
//             @Autowired
//             private StringRedisTemplate redisTemplate;
//
//             @Around("@annotation(cacheable)")
//             public Object around(ProceedingJoinPoint pjp, Cacheable cacheable) throws Throwable {
//                 // ① 解析缓存 Key（支持 SpEL）
//                 String key = parseKey(cacheable.key(), pjp);
//
//                 // ② 查询缓存
//                 String cachedValue = redisTemplate.opsForValue().get(key);
//                 if (cachedValue != null) {
//                     System.out.println("命中缓存：" + key);
//                     return JSON.parseObject(cachedValue, getReturnType(pjp));
//                 }
//
//                 // ③ 执行目标方法
//                 Object result = pjp.proceed();
//
//                 // ④ 写入缓存
//                 String jsonValue = JSON.toJSONString(result);
//                 redisTemplate.opsForValue().set(
//                     key,
//                     jsonValue,
//                     cacheable.expire(),
//                     cacheable.timeUnit()
//                 );
//
//                 System.out.println("写入缓存：" + key);
//                 return result;
//             }
//
//             private String parseKey(String keyExpression, ProceedingJoinPoint pjp) {
//                 // 简单实现：支持 #paramName 语法
//                 if (keyExpression.startsWith("#")) {
//                     String paramName = keyExpression.substring(1);
//                     Object[] args = pjp.getArgs();
//                     String[] paramNames = ((MethodSignature) pjp.getSignature()).getParameterNames();
//
//                     for (int i = 0; i < paramNames.length; i++) {
//                         if (paramNames[i].equals(paramName)) {
//                             return args[i].toString();
//                         }
//                     }
//                 }
//                 return keyExpression;
//             }
//         }
//         */
//
//         /**
//          * 使用示例
//          */
//         /*
//         @Service
//         public class DishServiceImpl implements DishService {
//
//             @Cacheable(key = "#categoryId", expire = 3600)
//             public List<DishVO> listByCategory(Long categoryId) {
//                 // 这个方法会被缓存 1 小时
//                 return dishMapper.listByCategory(categoryId);
//             }
//         }
//         */
//     }
//
//
//     // =========================================================================
//     // 结束语
//     // =========================================================================
//
//     /**
//      * ============================================================================
//      * 面试技巧总结
//      * ============================================================================
//      *
//      * 1. 回答问题结构化
//      *    - 先说整体思路
//      *    - 再说具体实现
//      *    - 最后说优化方案
//      *
//      * 2. 主动展示深度
//      *    - 不只说"怎么做"，还要说"为什么"
//      *    - 对比不同方案的优缺点
//      *    - 提到实际项目的数据和案例
//      *
//      * 3. 引导到自己熟悉的领域
//      *    - 遇到不会的问题，可以关联到相关知识
//      *    - 例如：问数据库优化 → 聊到索引、分表、缓存
//      *
//      * 4. 诚实但有技巧
//      *    - 不会就说不会，但要表示愿意学习
//      *    - "这个问题我不太熟悉，但我了解相关的..."
//      *
//      * 5. 准备反问环节
//      *    - "团队目前的技术栈是什么？"
//      *    - "这个岗位的主要工作内容？"
//      *    - "公司对新人的培养机制？"
//      *
//      * 祝你面试顺利！拿到心仪的 Offer！🎉
//      *
//      * ============================================================================
//      */
// }
