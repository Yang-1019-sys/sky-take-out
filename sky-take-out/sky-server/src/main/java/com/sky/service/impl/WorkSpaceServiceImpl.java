package com.sky.service.impl;

import com.sky.constant.StatusConstant;
import com.sky.entity.Orders;
import com.sky.mapper.DishMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.WorkSpaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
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
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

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

    /**
     * 查询订单管理数据
     * @param begin
     * @param end
     * @return
     */
    @Override
    public OrderOverViewVO getOverviewOrders(LocalDateTime begin, LocalDateTime end) {
        Map map = new HashMap();
        map.put("begin",begin);
        map.put("end",end);
        // 全部订单
        Integer allOrders = orderMapper.countByMap(map);
        //待接单数量
        map.put("status", Orders.TO_BE_CONFIRMED);
        Integer waitingOrders = orderMapper.countByMap(map);
        //待派送数量
        map.put("status", Orders.CONFIRMED);
        Integer deliveredOrders = orderMapper.countByMap(map);
        //已完成数量
        map.put("status", Orders.COMPLETED);
        Integer completedOrders = orderMapper.countByMap(map);
        //已取消数量
        map.put("status", Orders.CANCELLED);
        Integer cancelledOrders = orderMapper.countByMap(map);

        OrderOverViewVO orderOverViewVO = new OrderOverViewVO(waitingOrders,deliveredOrders,completedOrders,cancelledOrders,allOrders);
        return orderOverViewVO;
    }

    /**
     * 查询菜品总览
     * @return
     */
    @Override
    public DishOverViewVO dishOverView() {
        Map map = new HashMap();
        // 起售菜品数量
        map.put("status", StatusConstant.ENABLE);
        Integer sold = dishMapper.countByMap(map);
        // 停售菜品数量
        map.put("status", StatusConstant.DISABLE);
        Integer discontinued = dishMapper.countByMap(map);

        DishOverViewVO dishOverViewVO = new DishOverViewVO(sold, discontinued);
        return dishOverViewVO;
    }

    /**
     * 查询套餐数量
     * @return
     */
    @Override
    public SetmealOverViewVO setmealOverView() {
        Map map = new HashMap();
        // 起售菜品数量
        map.put("status", StatusConstant.ENABLE);
        Integer sold = setmealMapper.countByMap(map);
        // 停售菜品数量
        map.put("status", StatusConstant.DISABLE);
        Integer discontinued = setmealMapper.countByMap(map);

        SetmealOverViewVO setmealOverViewVO = new SetmealOverViewVO(sold, discontinued);
        return setmealOverViewVO;
    }
}
