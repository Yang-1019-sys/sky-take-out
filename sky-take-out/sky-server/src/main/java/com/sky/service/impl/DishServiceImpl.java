package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.entity.SetmealDish;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetMealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private DishFlavorMapper dishFlavorMapper;
    @Autowired
    private SetMealDishMapper setMealDishMapper;


    /**
     * 新增菜品
     * @param dishDTO
     */
    @Override
    @Transactional
    public void add(DishDTO dishDTO) {
        // 新建菜品
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        // 状态，默认停售
        dish.setStatus(StatusConstant.DISABLE);

        dishMapper.add(dish);
        // 获取数据回显的id
        Long id = dish.getId();
        // 新建菜品口味，一个菜品有多个口味，批处理
        List<DishFlavor> flavorList = dishDTO.getFlavors();
        // 判断口味是否为空
        if(flavorList != null && flavorList.size() > 0){
            for (DishFlavor flavor:flavorList){
                flavor.setDishId(id);
            }
            dishFlavorMapper.addDishFlavors(flavorList);
        }
    }

    /**
     * 菜品分页查询
     * @param dishPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(DishPageQueryDTO dishPageQueryDTO) {
        PageHelper.startPage(dishPageQueryDTO.getPage(),dishPageQueryDTO.getPageSize());
        Page<DishVO> page = dishMapper.pageQuery(dishPageQueryDTO);
        PageResult pageResult = new PageResult(page.getTotal(), page.getResult());
        return pageResult;
    }

    /**
     * 菜品起售停售
     * @param id
     * @param status
     */
    @Override
    public void dishStatus(Long id, Integer status) {
        Dish dish = new Dish();
        dish.setStatus(status);
        dish.setId(id);
        dishMapper.update(dish);
    }

    /**
     * 修改菜品
     * @param dishDTO
     */
    @Override
    @Transactional
    public void updateDish(DishDTO dishDTO) {
        // 修改菜品
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO,dish);
        dishMapper.update(dish);

        // 修改口味
        // 先删除
        dishFlavorMapper.deleteByDishId(dish.getId());

        // 再新增
        // 菜品口味，一个菜品有多个口味，批处理
        List<DishFlavor> flavorList = dishDTO.getFlavors();
        // 判断口味是否为空
        if(flavorList != null && flavorList.size() > 0){
            for (DishFlavor flavor:flavorList){
                flavor.setDishId(dish.getId());
            }
            dishFlavorMapper.addDishFlavors(flavorList);
        }
    }

    /**
     * 根据id查询菜品
     * @param id
     * @return
     */
    @Override
    public DishVO getById(Long id) {
        // 查询菜品表
        Dish dish = dishMapper.getById(id);
        // 查询口味表
        List<DishFlavor> dishFlavorList = dishFlavorMapper.getByDishId(id);

        // 处理得到的数据
        DishVO dishVO = new DishVO();
        BeanUtils.copyProperties(dish,dishVO);
        dishVO.setFlavors(dishFlavorList);
        return dishVO;
    }

    /**
     * 根据分类id查询菜品
     * @param categoryId
     * @return
     */
    @Override
    public List<Dish> getByCateId(Long categoryId) {
        List<Dish> dishList = dishMapper.getByCateId(categoryId);
        return dishList;
    }

    /**
     * 根据id批量删除菜品
     * @param ids
     */
    @Override
    @Transactional
    public void deleteByIds(List<Long> ids) {
        // 在售状态
        for(Long id:ids){
            Dish dish = dishMapper.getById(id);
            if(dish.getStatus() == StatusConstant.ENABLE){
                throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
            }
        }

        // 是否关联套餐
        for(Long id:ids){
            SetmealDish setmealDish = setMealDishMapper.getByDishId(id);
            if(setmealDish != null){
                throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
            }
        }

        // 删除菜品
        dishMapper.deleteByIds(ids);
        // 删除口味
        dishFlavorMapper.deleteByDishIds(ids);
    }

    /**
     * c端根据分类id查询菜品
     * @param dish
     * @return
     */
    @Override
    public List<DishVO> userDishlist(Dish dish) {
        List<Dish> dishList = dishMapper.list(dish);
        List<DishVO> dishVOList = new ArrayList<>();

        for (Dish d:dishList){
            DishVO dishVO = new DishVO();
            BeanUtils.copyProperties(d,dishVO);

            // 根据菜品id查询对应口味
            List<DishFlavor> flavors = dishFlavorMapper.getByDishId(d.getId());

            dishVO.setFlavors(flavors);
            dishVOList.add(dishVO);
        }
        return dishVOList;
    }
}
