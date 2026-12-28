package com.sky.service.impl;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.WorkSpaceService;
import com.sky.vo.BusinessDataVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class WorkSpaceServiceImpl implements WorkSpaceService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 查询今日运营数据
     * @param begin
     * @param end
     * @return
     */
    @Override
    public BusinessDataVO getBusinessData(LocalDateTime begin, LocalDateTime end) {
        /**
         * 营业额      汇总当日已完成订单的金额
         * 有效订单    汇总当日已完成状态的订单总条数
         * 订单完成率  有效订单数/总订单数
         * 平均客单价  营业额/有效订单数
         * 新增用户    汇总当日新增用户数
         */

        Map map = new HashMap();
        map.put("begin",begin);
        map.put("end",end);
        // 总订单数
        Integer totalOrderCount = orderMapper.countByMap(map);

        map.put("status", Orders.COMPLETED);
        // 有效订单数
        Integer validOrderCount = orderMapper.countByMap(map);

        // 营业额
        Double turnover = orderMapper.sumByMap(map);
        turnover = turnover == null ? 0 : turnover;

        // 订单完成率
        Double orderCompleteRate = 0.0;
        // 平均客单价
        Double unitPrice = 0.0;

        if (totalOrderCount != null && validOrderCount != null) {
            // 订单完成率
            orderCompleteRate = validOrderCount.doubleValue() / totalOrderCount;
            // 平均客单价
            unitPrice = turnover / validOrderCount;
        }

        // 新增用户数
        Integer newUsers = userMapper.countByMap(map);

        BusinessDataVO businessDataVO = new BusinessDataVO(turnover,validOrderCount,orderCompleteRate,unitPrice,newUsers);
        return businessDataVO;
    }
}
