package com.decoration.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.decoration.common.PageResult;
import com.decoration.common.Result;
import com.decoration.dto.OrderCreateRequest;
import com.decoration.dto.OrderDTO;
import com.decoration.service.MerchantService;
import com.decoration.service.OrderService;
import com.decoration.service.impl.UserServiceImpl;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private MerchantService merchantService;

    @Autowired
    private UserServiceImpl userServiceImpl;

    @PostMapping("/create")
    public Result<OrderDTO> createOrder(HttpServletRequest request, @Valid @RequestBody OrderCreateRequest createRequest) {
        Long userId = getUserId(request);
        if (userId == null) {
            userId = 1L;
        }
        if (userId == null) {
            return Result.error(401, "无效的Token");
        }
        OrderDTO order = orderService.createOrder(userId, createRequest);
        return Result.success(order);
    }

    @GetMapping("/{id}")
    public Result<OrderDTO> getOrderById(@PathVariable Long id) {
        OrderDTO order = orderService.getOrderById(id);
        return Result.success(order);
    }

    @GetMapping("/list")
    public Result<PageResult<OrderDTO>> getUserOrders(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer status) {
        Long userId = getUserId(request);
        if (userId == null) {
            userId = 1L;
        }
        Page<OrderDTO> page = new Page<>(current, size);
        IPage<OrderDTO> result = orderService.getUserOrders(page, userId, status);
        PageResult<OrderDTO> pageResult = new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
        return Result.success(pageResult);
    }

    @GetMapping("/merchant/list")
    public Result<PageResult<OrderDTO>> getMerchantOrders(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer status) {
        Long userId = getUserId(request);
        if (userId == null) {
            userId = 1L;
        }
        Page<OrderDTO> page = new Page<>(current, size);
        IPage<OrderDTO> result = orderService.getMerchantOrders(page, userId, status);
        PageResult<OrderDTO> pageResult = new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
        return Result.success(pageResult);
    }

    @GetMapping("/admin/list")
    public Result<PageResult<OrderDTO>> getAdminOrders(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        Page<OrderDTO> page = new Page<>(current, size);
        IPage<OrderDTO> result = orderService.getAdminOrders(page, status, keyword);
        PageResult<OrderDTO> pageResult = new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
        return Result.success(pageResult);
    }

    @GetMapping("/pending")
    public Result<PageResult<OrderDTO>> getPendingOrders(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            HttpServletRequest request) {
        Long userId = getUserId(request);
        
        Page<OrderDTO> page = new Page<>(current, size);
        IPage<OrderDTO> result = orderService.getPendingOrders(page, userId);
        PageResult<OrderDTO> pageResult = new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
        return Result.success(pageResult);
    }

    @GetMapping("/demands")
    public Result<PageResult<OrderDTO>> getDemands(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            HttpServletRequest request) {
        Long userId = getUserId(request);
        Page<OrderDTO> page = new Page<>(current, size);
        IPage<OrderDTO> result = orderService.getDemands(page, userId);
        PageResult<OrderDTO> pageResult = new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
        return Result.success(pageResult);
    }

    @PutMapping("/{id}/accept")
    public Result<OrderDTO> acceptOrder(HttpServletRequest request, @PathVariable Long id) {
        Long userId = getUserId(request);
        if (userId == null) {
            return Result.error(401, "无效的Token");
        }
        com.decoration.dto.MerchantDTO merchant = merchantService.getMyMerchant(userId);
        if (merchant == null || merchant.getId() == null) {
            return Result.error(400, "您还不是商家，无法接单");
        }
        OrderDTO order = orderService.acceptOrder(id, merchant.getId());
        return Result.success(order);
    }

    @PutMapping("/{id}/status")
    public Result<OrderDTO> updateOrderStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        Integer status = params.get("status");
        OrderDTO order = orderService.updateOrderStatus(id, status);
        return Result.success(order);
    }

    @PutMapping("/{id}/cancel")
    public Result<OrderDTO> cancelOrder(HttpServletRequest request, @PathVariable Long id) {
        Long userId = getUserId(request);
        Integer userRole = getUserRole(request);
        OrderDTO order = orderService.cancelOrder(id, userId, userRole);
        return Result.success(order);
    }

    @DeleteMapping("/admin/{id}")
    public Result<Void> deleteAdminOrder(@PathVariable Long id) {
        orderService.deleteAdminOrder(id);
        return Result.success();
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
    
    private Integer getUserRole(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        if (token == null || token.isEmpty() || "undefined".equals(token) || "null".equals(token)) {
            return null;
        }
        
        try {
            if (userServiceImpl.validateToken(token)) {
                return userServiceImpl.getUserRoleFromToken(token);
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}
