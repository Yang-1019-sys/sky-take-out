package com.sky.service;

import com.sky.entity.AddressBook;

import java.util.List;

public interface AddressBookService {

    /**
     * 新增地址
     * @param addressBook
     */
    void add(AddressBook addressBook);

    /**
     * 查询当前登录用户的所有地址信息
     * @param userId
     * @return
     */
    List<AddressBook> getList(Long userId);

    /**
     * 设置默认地址
     * @param addressBook
     */
    void defaultAddress(AddressBook addressBook);

    /**
     * 查询默认地址
     * @return
     */
    AddressBook getDefaultAddress();

    /**
     * 根据id查询地址
     * @param id
     * @return
     */
    AddressBook getAddress(Long id);

    /**
     * 根据id修改地址
     * @param addressBook
     */
    void update(AddressBook addressBook);

    /**
     * 根据id删除地址
     * @param id
     */
    void deleteById(Long id);
}
