package com.sky.service.impl;

import com.sky.constant.StatusConstant;
import com.sky.dto.SetmealDTO;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.mapper.SetMealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.service.SetmealService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SetmealServiceImpl implements SetmealService {

    @Autowired
    SetmealMapper setmealMapper;
    @Autowired
    SetMealDishMapper setMealDishMapper;

    /**
     * 新增套餐
     * @param setmealDTO
     */
    @Override
    @Transactional
    public void addSetmeal(SetmealDTO setmealDTO) {
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO,setmeal);
        // 设置状态，默认停售
        setmeal.setStatus(StatusConstant.DISABLE);
        setmealMapper.add(setmeal);

        // 获取数据回显id
        Long id = setmeal.getId();
        // 新建套餐菜品，批处理
        List<SetmealDish> setmealDishList = setmealDTO.getSetmealDishes();
        // 判断菜品是否为空
        if(setmealDishList != null && setmealDishList.size()>0){
            for (SetmealDish setmealDish:setmealDishList){
                setmealDish.setSetmealId(id);
            }
            setMealDishMapper.addDishes(setmealDishList);
        }


    }
}
