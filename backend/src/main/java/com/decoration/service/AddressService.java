package com.decoration.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.decoration.entity.Address;
import java.util.List;

public interface AddressService extends IService<Address> {
    List<Address> getUserAddresses(Long userId);
    Address addAddress(Long userId, Address address);
    Address updateAddress(Long userId, Address address);
    void deleteAddress(Long userId, Long addressId);
    void setDefaultAddress(Long userId, Long addressId);
}