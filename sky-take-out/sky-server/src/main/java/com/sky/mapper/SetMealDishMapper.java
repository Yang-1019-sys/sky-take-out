package com.sky.mapper;

import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SetMealDishMapper {
    /**
     * 根据dishId查询
     * @param DishId
     * @return
     */
    SetmealDish getByDishId(Long DishId);
}
