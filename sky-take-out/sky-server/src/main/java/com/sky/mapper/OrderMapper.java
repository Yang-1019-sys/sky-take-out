package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {

    /**
     * 新建订单
     * @param orders
     */
    void insert(Orders orders);

    /**
     * 通过订单号查询
     * @param orderNumber
     * @return
     */
    Orders queryByNumber(String orderNumber);

    /**
     * 更新数据
     * @param orders
     */
    void update(Orders orders);

    /**
     * 分页查询
     * @param
     * @return
     */
    Page<Orders> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 通过id获取订单
     * @param id
     * @return
     */
    Orders getById(Long id);

    /**
     * 数量统计
     * @param toBeConfirmed
     * @return
     */
    Integer countStatus(Integer toBeConfirmed);

    /**
     * 统计当天营业额
     * @param map
     * @return
     */
    Double sumByMap(Map map);

    /**
     * 统计订单数
     * @param map
     * @return
     */
    Integer countByMap(Map map);

    /**
     * 统计销量top10
     * @param map
     * @return
     */
    List<GoodsSalesDTO> getSaleTop10(Map map);

    /**
     * 查询超时订单
     * @param status
     * @param orderTime
     * @return
     */
    List<Orders> getByStatusAndOrderTimeLT(Integer status, LocalDateTime orderTime);
}
