package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkSpaceService;
import com.sky.vo.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private WorkSpaceService workSpaceService;

    /**
     * 统计一段时间内的营业额
     * @param begin
     * @param end
     * @return
     */
    @Override
    public TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end) {
        // 声明集合，存放从开始到结束的日期
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);
        while(!begin.equals(end)){
            // 计算日期
            begin = begin.plusDays(1);
            dateList.add(begin);
        }
        // 将日期集合构建为返回值类型的String dateList
        // 导入工具类org.apache.commons.lang3.StringUtils
        String dates = StringUtils.join(dateList, ',');

        // 查询营业额
        List<Double> turnoverList = new ArrayList<>();
        for(LocalDate date:dateList){
            // 查询对应日期的营业额，已完成订单合计
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            Map map = new HashMap();
            map.put("begin",beginTime);
            map.put("end",endTime);
            map.put("status", Orders.COMPLETED);
            Double turnover = orderMapper.sumByMap(map);
            // 判断返回是否为空
            turnover = turnover == null ? 0.0 : turnover;

            turnoverList.add(turnover);
        }
        String turnovers = StringUtils.join(turnoverList, ',');

        TurnoverReportVO turnoverReportVO = new TurnoverReportVO(dates,turnovers);
        return turnoverReportVO;
    }

    /**
     * 用户统计
     * @param begin
     * @param end
     * @return
     */
    @Override
    public UserReportVO getUserStatistics(LocalDate begin, LocalDate end) {
        // 日期，存放从开始到结束的日期
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);
        while(!begin.equals(end)){
            // 计算日期
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        // 用户总量
        List<Integer> totalUserList = new ArrayList<>();
        // 新增用户
        List<Integer> newUserList = new ArrayList<>();

        for(LocalDate date:dateList){
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            Map map = new HashMap();
            map.put("end",endTime);
            // 总用户数量，此时只有结束日期，统计到总数
            Integer totalUser = userMapper.countByMap(map);
            // 每天新增用户数量
            map.put("begin",beginTime);
            Integer newUser = userMapper.countByMap(map);
            // 放入相应集合
            totalUserList.add(totalUser);
            newUserList.add(newUser);
        }

        // 封装vo对象
        // 将日期集合构建为返回值类型的String dateList
        // 导入工具类org.apache.commons.lang3.StringUtils
        String dates = StringUtils.join(dateList, ',');
        String totalUsers = StringUtils.join(totalUserList, ',');
        String newUsers = StringUtils.join(newUserList, ',');

        UserReportVO userReportVO = new UserReportVO(dates,totalUsers,newUsers);
        return userReportVO;
    }

    /**
     * 统计一段时间内的订单数据
     * @param begin
     * @param end
     * @return
     */
    @Override
    public OrderReportVO getOrdersStatistics(LocalDate begin, LocalDate end) {
        // 日期
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);
        while(!begin.equals(end)){
            // 计算日期
            begin = begin.plusDays(1);
            dateList.add(begin);
        }
        // 每日订单数
        List<Integer> orderCountList = new ArrayList<>();
        // 每日有效订单数
        List<Integer> validOrderCountList = new ArrayList<>();

        for(LocalDate date:dateList){
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            Map map = new HashMap();
            map.put("begin",beginTime);
            map.put("end",endTime);
            // 每日订单数
            Integer orderCount = orderMapper.countByMap(map);
            // 每日有效订单数
            map.put("status", Orders.COMPLETED);
            Integer validOrderCount = orderMapper.countByMap(map);

            // 放入相应集合
            orderCountList.add(orderCount);
            validOrderCountList.add(validOrderCount);
        }

        // 订单总数
        Integer totalOrderCount = 0;
        for (int i = 0; i < orderCountList.size(); i++) {
           totalOrderCount = totalOrderCount + orderCountList.get(i);
       }

        // 有效订单数
        Integer totalValidOrderCount = 0;
        for (int i = 0; i < validOrderCountList.size(); i++) {
            totalValidOrderCount = totalValidOrderCount + validOrderCountList.get(i);
        }

        // 订单完成率
        Double orderCompletionRate = 0.0;
        if(totalOrderCount != 0){
            orderCompletionRate = totalValidOrderCount.doubleValue() / totalOrderCount;
        }

        // 封装vo对象
        String dates = StringUtils.join(dateList, ',');
        String orderCounts = StringUtils.join(orderCountList, ',');
        String validOrderCounts = StringUtils.join(validOrderCountList, ',');
        OrderReportVO orderReportVO = new OrderReportVO(dates,orderCounts,validOrderCounts,totalOrderCount,totalValidOrderCount,orderCompletionRate);
        return orderReportVO;
    }

    /**
     * 统计一段时间内的销量排名top10
     * @param begin
     * @param end
     * @return
     */
    @Override
    public SalesTop10ReportVO getTop10(LocalDate begin, LocalDate end) {
        LocalDateTime beginTime = LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(end, LocalTime.MAX);

        Map map = new HashMap();
        map.put("begin",beginTime);
        map.put("end",endTime);
        map.put("status", Orders.COMPLETED);
        List<GoodsSalesDTO> salesTop10 = orderMapper.getSaleTop10(map);
        // 处理查询到的结果
        List<String> goodsList = new ArrayList<>();
        List<String> numbersList = new ArrayList<>();
        for(GoodsSalesDTO goods:salesTop10){
            goodsList.add(goods.getName());
            numbersList.add(String.valueOf(goods.getNumber()));
        }
        // 封装vo对象
        String goods = StringUtils.join(goodsList, ',');
        String numbers = StringUtils.join(numbersList, ',');
        SalesTop10ReportVO salesTop10ReportVO = new SalesTop10ReportVO(goods,numbers);
        return salesTop10ReportVO;
    }

    /**
     * 导出数据表
     * @param response
     */
    @Override
    public void exportData(HttpServletResponse response) {
        // 查询数据库，获取营业数据，查询最近30天的运营数据
        LocalDate dateBegin = LocalDate.now().minusDays(30);
        LocalDate dateEnd = LocalDate.now().minusDays(1);
        //查询概览数据
        BusinessDataVO businessDataVO = workSpaceService.getBusinessData(LocalDateTime.of(dateBegin, LocalTime.MIN), LocalDateTime.of(dateEnd, LocalTime.MAX));

        // 通过POI将数据写入excel
        //获得这个类对象，获得类加载器，从类路径下读取资源返回一个输入流对象
        InputStream in = this.getClass().getClassLoader().getResourceAsStream("template/运营数据报表模板.xlsx");

        try {
            //基于模板文件创建一个新的Excel文件
            XSSFWorkbook excel = new XSSFWorkbook(in);
            //获取表格文件的Sheet页
            XSSFSheet sheet = excel.getSheet("Sheet1");
            //填充数据--时间
            sheet.getRow(2).getCell(0).setCellValue("时间:"+dateBegin+"至"+dateEnd);
            //获得第5行
            XSSFRow row = sheet.getRow(4);
            row.getCell(1).setCellValue(businessDataVO.getTurnover());
            row.getCell(3).setCellValue(businessDataVO.getOrderCompletionRate());
            row.getCell(5).setCellValue(businessDataVO.getNewUsers());

            //获得第6行
            row= sheet.getRow(5);
            row.getCell(1).setCellValue(businessDataVO.getValidOrderCount());
            row.getCell(3).setCellValue(businessDataVO.getUnitPrice());


            //填充明细数据
            for(int i=0;i<30;i++){
                LocalDate date =dateBegin.plusDays(i);
                //查询某一天的营业数据
                BusinessDataVO businessData = workSpaceService.getBusinessData(LocalDateTime.of(date, LocalTime.MIN), LocalDateTime.of(date, LocalTime.MAX));

                //获得某一行
                row = sheet.getRow(8 + i);
                row.getCell(0).setCellValue(date.toString());
                row.getCell(1).setCellValue(businessData.getTurnover());
                row.getCell(2).setCellValue(businessData.getValidOrderCount());
                row.getCell(3).setCellValue(businessData.getOrderCompletionRate());
                row.getCell(4).setCellValue(businessData.getUnitPrice());
                row.getCell(5).setCellValue(businessData.getNewUsers());
            }

            //3.通过输出流将Excel下载到客户端浏览器
            ServletOutputStream out = response.getOutputStream();
            excel.write(out);

            //关闭资源
            out.close();
            excel.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
