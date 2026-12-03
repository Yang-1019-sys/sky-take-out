package com.sky.mapper;

import com.sky.entity.Dish;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DishMapper {

    /**
     * 根据分类id查询菜品
     * @param id
     * @return
     */
    List<Dish> getByCateId(Long id);

    /**
     * 新增菜品
     * @param dish
     */
    void add(Dish dish);
}
