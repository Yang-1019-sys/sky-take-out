package com.sky.controller.user;

import com.sky.constant.StatusConstant;
import com.sky.entity.Dish;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜品管理
 */


@RestController("userDishController")
@RequestMapping("/user/dish")
@Slf4j
@Api(tags = "c端-菜品相关接口")
public class DishController {

    @Autowired
    private DishService dishService;
    @Autowired
    private RedisTemplate redisTemplate;


    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    public Result<List<DishVO>> iist(Long categoryId){
        // 构造redis中的key
        String key = "dish_" + categoryId;
        // 查询redis中是否存在菜品数据
        List<DishVO> dishList = (List<DishVO>) redisTemplate.opsForValue().get(key);

        // 如果存在，直接返回
        if(dishList != null && dishList.size() > 0){
            return Result.success(dishList);
        }

        Dish dish = new Dish();
        dish.setCategoryId(categoryId);
        dish.setStatus(StatusConstant.ENABLE);
        dishList = dishService.userDishlist(dish);

        // 如果不存在，查询数据库，将查到的数据放入redis
        redisTemplate.opsForValue().set(key,dishList);

        return Result.success(dishList);
    }
}
