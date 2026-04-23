package com.decoration.controller;

import com.decoration.common.Result;
import com.decoration.entity.Address;
import com.decoration.service.AddressService;
import com.decoration.service.impl.UserServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/address")
public class AddressController {

    @Autowired
    private AddressService addressService;

    @Autowired
    private UserServiceImpl userServiceImpl;

    @GetMapping("/list")
    public Result<List<Address>> getAddressList(HttpServletRequest request) {
        Long userId = getUserId(request);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        List<Address> addresses = addressService.getUserAddresses(userId);
        return Result.success(addresses);
    }

    @PostMapping
    public Result<Address> addAddress(HttpServletRequest request, @RequestBody Address address) {
        Long userId = getUserId(request);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        Address result = addressService.addAddress(userId, address);
        return Result.success(result);
    }

    @PutMapping("/{id}")
    public Result<Address> updateAddress(HttpServletRequest request, @PathVariable Long id, @RequestBody Address address) {
        Long userId = getUserId(request);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        address.setId(id);
        Address result = addressService.updateAddress(userId, address);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteAddress(HttpServletRequest request, @PathVariable Long id) {
        Long userId = getUserId(request);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        addressService.deleteAddress(userId, id);
        return Result.success(null);
    }

    @PutMapping("/{id}/default")
    public Result<Void> setDefaultAddress(HttpServletRequest request, @PathVariable Long id) {
        Long userId = getUserId(request);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        addressService.setDefaultAddress(userId, id);
        return Result.success(null);
    }

    private Long getUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        if (token == null || token.isEmpty() || "undefined".equals(token) || "null".equals(token)) {
            String userIdStr = request.getHeader("X-User-Id");
            if (userIdStr != null && !userIdStr.isEmpty() && !"undefined".equals(userIdStr) && !"null".equals(userIdStr)) {
                try {
                    return Long.parseLong(userIdStr);
                } catch (NumberFormatException e) {
                    return null;
                }
            }
            return null;
        }
        
        try {
            if (userServiceImpl.validateToken(token)) {
                return userServiceImpl.getUserIdFromToken(token);
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
