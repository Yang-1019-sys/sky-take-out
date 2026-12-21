package com.sky.service.impl;

import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.entity.AddressBook;
import com.sky.mapper.AddressBookMapper;
import com.sky.service.AddressBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressBookServiceImpl implements AddressBookService {

    @Autowired
    private AddressBookMapper addressBookMapper;

    /**
     * 新增地址
     * @param addressBook
     */
    @Override
    public void add(AddressBook addressBook) {
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBook.setIsDefault(StatusConstant.DISABLE);
        List<AddressBook> addressBookList = addressBookMapper.query(BaseContext.getCurrentId());
        addressBookMapper.insert(addressBook);
        // mapper中数据回显，获取到id
        // 当前没有地址时，将该地址改为默认地址
        if(addressBookList.size() == 0){
            // 修改状态
            addressBook.setIsDefault(StatusConstant.ENABLE);
            addressBookMapper.update(addressBook);
        }

    }

    /**
     * 查询当前登录用户的所有地址信息
     * @param userId
     * @return
     */
    @Override
    public List<AddressBook> getList(Long userId) {
        List<AddressBook> addressBookList = addressBookMapper.query(userId);
        return addressBookList;
    }

    /**
     * 设置默认地址
     * @param addressBook
     */
    @Override
    @Transactional
    public void defaultAddress(AddressBook addressBook) {
        // 将当前用户所有地址改为非默认地址
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBook.setIsDefault(StatusConstant.DISABLE);
        addressBookMapper.updateAddresses(addressBook);

        // 将当前地址改为默认地址
        addressBook.setIsDefault(StatusConstant.ENABLE);
        addressBookMapper.update(addressBook);
    }

    /**
     * 查询默认地址
     * @return
     */
    @Override
    public AddressBook getDefaultAddress() {
        AddressBook addressBook = new AddressBook();
        addressBook.setUserId(BaseContext.getCurrentId());
        addressBook.setIsDefault(StatusConstant.ENABLE);
        AddressBook add = addressBookMapper.queryOne(addressBook);
        return add;
    }

    /**
     * 根据id查询地址
     * @param id
     * @return
     */
    @Override
    public AddressBook getAddress(Long id) {
        AddressBook addressBook = new AddressBook();
        addressBook.setId(id);
        AddressBook add = addressBookMapper.queryOne(addressBook);
        return add;
    }

    /**
     * 根据id修改地址
     * @param addressBook
     */
    @Override
    public void update(AddressBook addressBook) {
        addressBookMapper.update(addressBook);
    }

    /**
     * 根据id删除地址
     * @param id
     */
    @Override
    public void deleteById(Long id) {
        // 通过id获取地址，判断当前地址是否为默认地址
        AddressBook addressBook = new AddressBook();
        addressBook.setId(id);
        AddressBook address= addressBookMapper.queryOne(addressBook);
        addressBookMapper.delete(id);
        if(address.getIsDefault() == StatusConstant.ENABLE){
            // 是 设置新地址
            List<AddressBook> addressBookList = addressBookMapper.query(BaseContext.getCurrentId());
            if(addressBookList.size()>0){
                addressBookList.get(0).setIsDefault(StatusConstant.ENABLE);
                addressBookMapper.update(addressBookList.get(0));
            }

        }

    }
}
