package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.service.ReportService;
import com.sky.vo.TurnoverReportVO;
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
}
