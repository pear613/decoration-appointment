package com.decoration.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.decoration.dto.OrderCreateRequest;
import com.decoration.dto.OrderDTO;
import com.decoration.entity.AppointmentOrder;

public interface OrderService extends IService<AppointmentOrder> {
    OrderDTO createOrder(Long userId, OrderCreateRequest request);
    OrderDTO getOrderById(Long orderId);
    IPage<OrderDTO> getUserOrders(Page<OrderDTO> page, Long userId, Integer status);
    IPage<OrderDTO> getMerchantOrders(Page<OrderDTO> page, Long merchantId, Integer status);
    IPage<OrderDTO> getPendingOrders(Page<OrderDTO> page, Long currentUserId);
    IPage<OrderDTO> getDemands(Page<OrderDTO> page, Long currentUserId);
    IPage<OrderDTO> getAdminOrders(Page<OrderDTO> page, Integer status, String keyword);
    OrderDTO acceptOrder(Long orderId, Long merchantId);
    OrderDTO updateOrderStatus(Long orderId, Integer status);
    OrderDTO cancelOrder(Long orderId, Long userId, Integer userRole);
    void deleteAdminOrder(Long orderId);
}
