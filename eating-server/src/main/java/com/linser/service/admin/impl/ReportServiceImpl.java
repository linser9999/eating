package com.linser.service.admin.impl;

import com.linser.Mapper.DishMapper;
import com.linser.Mapper.OrderDetailMapper;
import com.linser.Mapper.OrdersMapper;
import com.linser.Mapper.SetmealMapper;
import com.linser.Mapper.UserMapper;
import com.linser.dto.GoodsSalesDTO;
import com.linser.entity.Orders;
import com.linser.service.admin.ReportService;
import com.linser.vo.BusinessDataVO;
import com.linser.vo.OrderReportVO;
import com.linser.vo.SalesTop10ReportVO;
import com.linser.vo.TurnoverReportVO;
import com.linser.vo.UserReportVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ReportServiceImpl implements ReportService {

    @Autowired
    private OrdersMapper ordersMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 根据时间区间统计营业额
     *
     * @param begin
     * @param end
     * @return
     */
    public TurnoverReportVO getTurnover(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);

        while (!begin.equals(end)) {
            begin = begin.plusDays(1);//日期计算，获得指定日期后 1 天的日期
            dateList.add(begin);
        }

        List<Double> turnoverList = new ArrayList<>();
        for (LocalDate date : dateList) {
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            Map map = new HashMap();
            map.put("status", Orders.COMPLETED);
            map.put("beginTime", beginTime);
            map.put("endTime", endTime);
            Double turnover = ordersMapper.sumByMap(map);
            turnover = turnover == null ? 0.0 : turnover;
            turnoverList.add(turnover);
        }

        //数据封装
        return TurnoverReportVO.builder()
                .dateList(StringUtils.join(dateList, ","))
                .turnoverList(StringUtils.join(turnoverList, ","))
                .build();
    }

    /**导出近 30 天的运营数据报表
     * @param response
     **/
    public void exportBusinessData(HttpServletResponse response) {
        LocalDate begin = LocalDate.now().minusDays(30);
        LocalDate end = LocalDate.now().minusDays(1);

        try {
            // 创建工作簿
            XSSFWorkbook excel = new XSSFWorkbook();
            // 创建 Sheet
            XSSFSheet sheet = excel.createSheet("运营数据报表");

            // 设置列宽
            sheet.setColumnWidth(0, 256 * 20);
            sheet.setColumnWidth(1, 256 * 20);
            sheet.setColumnWidth(2, 256 * 20);
            sheet.setColumnWidth(3, 256 * 20);
            sheet.setColumnWidth(4, 256 * 20);
            sheet.setColumnWidth(5, 256 * 20);
            sheet.setColumnWidth(6, 256 * 20);

            // 创建标题行（第 1 行）
            XSSFRow titleRow = sheet.createRow(0);
            XSSFCell titleCell = titleRow.createCell(0);
            titleCell.setCellValue("运营数据报表");

            // 合并单元格 A1:G1
            sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, 6));

            // 创建时间范围行（第 2 行）
            XSSFRow dateRow = sheet.createRow(1);
            XSSFCell dateCell = dateRow.createCell(0);
            dateCell.setCellValue("统计时间：" + begin + " 至 " + end);

            // 创建表头（第 3 行）
            XSSFRow headerRow = sheet.createRow(2);
            String[] headers = {"日期", "营业额", "有效订单数", "订单完成率", "平均客单价", "新增用户数"};
            for (int i = 0; i < headers.length; i++) {
                XSSFCell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }

            // 填充 30 天数据（从第 4 行开始）
            int rowNum = 3;
            for (LocalDate date = begin; !date.isAfter(end); date = date.plusDays(1)) {
                BusinessDataVO businessData = getBusinessData(
                        LocalDateTime.of(date, LocalTime.MIN),
                        LocalDateTime.of(date, LocalTime.MAX)
                );

                XSSFRow row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(date.toString());
                row.createCell(1).setCellValue(businessData.getTurnover());
                row.createCell(2).setCellValue(businessData.getValidOrderCount());
                row.createCell(3).setCellValue(businessData.getOrderCompletionRate());
                row.createCell(4).setCellValue(businessData.getUnitPrice());
                row.createCell(5).setCellValue(businessData.getNewUsers());
            }

            // 通过输出流将文件下载到客户端浏览器中
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String fileName = URLEncoder.encode("运营数据报表", "UTF-8").replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

            ServletOutputStream out = response.getOutputStream();
            excel.write(out);

            // 关闭资源
            out.flush();
            out.close();
            excel.close();

        } catch (Exception e) {
            log.error("导出 Excel 报表失败", e);
            throw new RuntimeException("导出 Excel 报表失败：" + e.getMessage());
        }
    }

    /**
     * 获取营业数据
     * @param beginTime
     * @param endTime
     * @return
     */
    private BusinessDataVO getBusinessData(LocalDateTime beginTime, LocalDateTime endTime) {
        //营业额
        Map<String, Object> map = new HashMap<>();
        map.put("status", Orders.COMPLETED);
        map.put("beginTime", beginTime);
        map.put("endTime", endTime);
        Double turnover = ordersMapper.sumByMap(map);
        turnover = turnover == null ? 0.0 : turnover;

        //有效订单数
        Integer validOrderCount = ordersMapper.countByStatus(Orders.COMPLETED);

        //订单完成率 = 已完成订单数 / (已完成订单数 + 已取消订单数)
        Integer cancelledOrders = ordersMapper.countByStatus(Orders.CANCELLED);
        Integer totalOrders = validOrderCount + cancelledOrders;
        Double orderCompletionRate = totalOrders == 0 ? 0.0 : (double) validOrderCount / totalOrders;

        //平均客单价 = 营业额 / 有效订单数
        Double unitPrice = validOrderCount == 0 ? 0.0 : turnover / validOrderCount;

        //新增用户数
        Integer newUsers = userMapper.countByBeginTimeAndEndTime(beginTime, endTime);

        return BusinessDataVO.builder()
                .turnover(turnover)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .unitPrice(unitPrice)
                .newUsers(newUsers)
                .build();
    }

    /**
     * 查询销量排名 top10
     * @param begin
     * @param end
     * @return
     */
    @Override
    public SalesTop10ReportVO getTop10(LocalDate begin, LocalDate end) {
        LocalDateTime beginTime = LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(end, LocalTime.MAX);

        // 查询销量前 10 的菜品或套餐
        List<GoodsSalesDTO> salesTop10 = orderDetailMapper.getTop10(beginTime, endTime);

        // 提取商品名称列表
        List<String> nameList = salesTop10.stream()
                .map(GoodsSalesDTO::getName)
                .collect(Collectors.toList());

        // 提取销量列表
        List<Integer> numberList = salesTop10.stream()
                .map(GoodsSalesDTO::getNumber)
                .collect(Collectors.toList());

        return SalesTop10ReportVO.builder()
                .nameList(StringUtils.join(nameList, ","))
                .numberList(StringUtils.join(numberList, ","))
                .build();
    }

    /**
     * 用户数据统计
     * @param begin
     * @param end
     * @return
     */
    @Override
    public UserReportVO getUserStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);

        while (!begin.equals(end)) {
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        List<Integer> newUserList = new ArrayList<>();
        List<Integer> totalUserList = new ArrayList<>();

        for (LocalDate date : dateList) {
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            // 新增用户数
            Integer newUserCount = userMapper.countByBeginTimeAndEndTime(beginTime, endTime);
            newUserList.add(newUserCount == null ? 0 : newUserCount);

            // 总用户数（截止到当天）
            Integer totalUserCount = userMapper.countByEndTime(endTime);
            totalUserList.add(totalUserCount == null ? 0 : totalUserCount);
        }

        return UserReportVO.builder()
                .dateList(StringUtils.join(dateList, ","))
                .newUserList(StringUtils.join(newUserList, ","))
                .totalUserList(StringUtils.join(totalUserList, ","))
                .build();
    }

    /**
     * 订单数据统计
     * @param begin
     * @param end
     * @return
     */
    @Override
    public OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end) {
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);

        while (!begin.equals(end)) {
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        List<Integer> orderCountList = new ArrayList<>();
        List<Integer> validOrderCountList = new ArrayList<>();
        Integer totalOrderCount = 0;
        Integer validOrderCount = 0;

        for (LocalDate date : dateList) {
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            // 当日订单总数
            Integer orderCount = ordersMapper.countByTimeRange(beginTime, endTime);
            orderCountList.add(orderCount == null ? 0 : orderCount);
            totalOrderCount += orderCount;

            // 当日有效订单数（已完成）
            Map<String, Object> map = new HashMap<>();
            map.put("status", Orders.COMPLETED);
            map.put("beginTime", beginTime);
            map.put("endTime", endTime);
            Integer validCount = ordersMapper.countByMap(map);
            validOrderCountList.add(validCount == null ? 0 : validCount);
            validOrderCount += validCount;
        }

        // 订单完成率 = 有效订单数 / 总订单数
        Double orderCompletionRate = totalOrderCount == 0 ? 0.0 : (double) validOrderCount / totalOrderCount;

        return OrderReportVO.builder()
                .dateList(StringUtils.join(dateList, ","))
                .orderCountList(StringUtils.join(orderCountList, ","))
                .validOrderCountList(StringUtils.join(validOrderCountList, ","))
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }
}
