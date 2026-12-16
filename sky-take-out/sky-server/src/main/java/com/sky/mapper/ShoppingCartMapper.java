package com.sky.mapper;

import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface ShoppingCartMapper {

    /**
     * 动态查询
     * @param shoppingCart
     * @return
     */
    List<ShoppingCart> query(ShoppingCart shoppingCart);

    /**
     * 添加数量
     * @param cart
     */
    void updateNumber(ShoppingCart cart);

    /**
     * 新增购物车
     * @param shoppingCart
     */
    void insert(ShoppingCart shoppingCart);

    /**
     * 清空购物车
     * @param userId
     */
    void deleteAll(Long userId);

    /**
     * 删除购物车中一件商品
     * @param shoppingCart
     */
    void deleteOne(ShoppingCart shoppingCart);
}
