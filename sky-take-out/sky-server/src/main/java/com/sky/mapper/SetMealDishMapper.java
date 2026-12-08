package com.sky.mapper;

import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SetMealDishMapper {

    /**
     * 根据dishId查询
     * @param DishId
     * @return
     */
    SetmealDish getByDishId(Long DishId);

    /**
     * 添加套餐菜品
     * @param setmealDishList
     */
    void addDishes(List<SetmealDish> setmealDishList);

    /**
     * 通过setmealIds批量删除
     * @param seatmealIds
     */
    void deleteBySetmealIds(List<Long> seatmealIds);

    /**
     * 根据setmealId查询
     * @param setmealId
     * @return
     */
    List<SetmealDish> getBySetmealId(Long setmealId);

    /**
     * 通过setmealId删除
     * @param setmealId
     */
    void deleteBySetmealId(Long setmealId);
}
