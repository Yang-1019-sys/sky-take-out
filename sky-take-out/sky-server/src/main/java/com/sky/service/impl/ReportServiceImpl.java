package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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
}
