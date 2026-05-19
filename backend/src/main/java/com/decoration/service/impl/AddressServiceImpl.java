package com.decoration.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.decoration.entity.Address;
import com.decoration.mapper.AddressMapper;
import com.decoration.service.AddressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AddressServiceImpl extends ServiceImpl<AddressMapper, Address> implements AddressService {

    @Override
    public List<Address> getUserAddresses(Long userId) {
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId);
        wrapper.orderByDesc(Address::getIsDefault);
        wrapper.orderByDesc(Address::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    @Transactional
    public Address addAddress(Long userId, Address address) {
        address.setUserId(userId);
        address.setCreateTime(LocalDateTime.now());
        address.setUpdateTime(LocalDateTime.now());
        
        if (address.getIsDefault() == null || address.getIsDefault() == 1) {
            clearDefault(userId);
            address.setIsDefault(1);
        }
        
        this.save(address);
        return address;
    }

    @Override
    @Transactional
    public Address updateAddress(Long userId, Address address) {
        Address existing = this.getById(address.getId());
        if (existing == null || !existing.getUserId().equals(userId)) {
            throw new IllegalArgumentException("地址不存在");
        }
        
        address.setUpdateTime(LocalDateTime.now());
        
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefault(userId);
        }
        
        this.updateById(address);
        return this.getById(address.getId());
    }

    @Override
    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = this.getById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new IllegalArgumentException("地址不存在");
        }
        this.removeById(addressId);
    }

    @Override
    @Transactional
    public void setDefaultAddress(Long userId, Long addressId) {
        Address address = this.getById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new IllegalArgumentException("地址不存在");
        }
        clearDefault(userId);
        address.setIsDefault(1);
        address.setUpdateTime(LocalDateTime.now());
        this.updateById(address);
    }

    private void clearDefault(Long userId) {
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId);
        wrapper.eq(Address::getIsDefault, 1);
        List<Address> defaultAddresses = this.list(wrapper);
        for (Address a : defaultAddresses) {
            a.setIsDefault(0);
            this.updateById(a);
        }
    }
}
