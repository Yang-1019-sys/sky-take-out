package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DishFlavorMapper {
    /**
     * 新增菜品口味（批处理）
     *
     * @param flavorList
     */
    void addDishFlavors(List<DishFlavor> flavorList);

    /**
     * 根据dishId删除口味
     *
     * @param dishId
     */
    void deleteByDishId(Long dishId);

    /**
     * 根据dishId查询当前菜品口味
     *
     * @param dishId
     * @return
     */
    List<DishFlavor> getByDishId(Long dishId);

    /**
     * 根据dishIds批量删除口味
     *
     * @param dishIds
     */
    void deleteByDishIds(List<Long> dishIds);
}
