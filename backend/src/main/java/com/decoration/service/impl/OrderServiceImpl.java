package com.decoration.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.decoration.dto.OrderCreateRequest;
import com.decoration.dto.OrderDTO;
import com.decoration.entity.AppointmentOrder;
import com.decoration.entity.Category;
import com.decoration.entity.Merchant;
import com.decoration.entity.User;
import com.decoration.mapper.AppointmentOrderMapper;
import com.decoration.mapper.CategoryMapper;
import com.decoration.mapper.ConstructionNodeMapper;
import com.decoration.mapper.MerchantMapper;
import com.decoration.mapper.ReviewMapper;
import com.decoration.mapper.UserMapper;
import com.decoration.service.OrderService;
import com.decoration.service.impl.ConstructionNodeServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OrderServiceImpl extends ServiceImpl<AppointmentOrderMapper, AppointmentOrder> implements OrderService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MerchantMapper merchantMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private ConstructionNodeServiceImpl constructionNodeService;

    @Autowired
    private ConstructionNodeMapper constructionNodeMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Override
    @Transactional
    public OrderDTO createOrder(Long userId, OrderCreateRequest request) {
        if (request.getMerchantId() != null && request.getAppointmentTime() != null) {
            LocalDateTime appointmentTime = parseAppointmentTime(request.getAppointmentTime());
            checkScheduleConflict(request.getMerchantId(), appointmentTime);
        }
        
        AppointmentOrder order = new AppointmentOrder();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setMerchantId(request.getMerchantId() != null ? request.getMerchantId() : 0L);
        order.setCategoryId(request.getCategoryId());
        order.setHouseAddress(request.getHouseAddress());
        order.setHouseArea(request.getHouseArea());
        order.setBudgetMin(request.getBudgetMin());
        order.setBudgetMax(request.getBudgetMax());
        LocalDateTime appointmentTime = parseAppointmentTime(request.getAppointmentTime());
        if (appointmentTime != null) {
            order.setAppointmentTime(appointmentTime);
        }
        order.setContactPhone(request.getContactPhone());
        order.setRemark(request.getRemark());
        order.setStatus(0);
        order.setDemandType(request.getMerchantId() == null ? 1 : 0);
        
        this.save(order);
        
        constructionNodeService.initDefaultNodes(order.getId());
        
        return getOrderDetail(order.getId());
    }

    @Override
    public OrderDTO getOrderById(Long orderId) {
        return getOrderDetail(orderId);
    }

    @Override
    public IPage<OrderDTO> getUserOrders(Page<OrderDTO> page, Long userId, Integer status) {
        Page<AppointmentOrder> orderPage = new Page<>(page.getCurrent(), page.getSize());
        LambdaQueryWrapper<AppointmentOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppointmentOrder::getUserId, userId);
        if (status != null) {
            wrapper.eq(AppointmentOrder::getStatus, status);
        }
        wrapper.orderByDesc(AppointmentOrder::getCreateTime);
        
        IPage<AppointmentOrder> result = this.page(orderPage, wrapper);
        
        return result.convert(this::convertToDTO);
    }

    @Override
    public IPage<OrderDTO> getMerchantOrders(Page<OrderDTO> page, Long merchantId, Integer status) {
        Long merchantUserId = merchantId;
        LambdaQueryWrapper<Merchant> merchantWrapper = new LambdaQueryWrapper<>();
        merchantWrapper.eq(Merchant::getUserId, merchantId);
        Merchant merchant = merchantMapper.selectOne(merchantWrapper);
        
        if (merchant == null) {
            return new Page<>(page.getCurrent(), page.getSize());
        }
        
        final Long actualMerchantId = merchant.getId();
        
        Page<AppointmentOrder> orderPage = new Page<>(page.getCurrent(), page.getSize());
        LambdaQueryWrapper<AppointmentOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppointmentOrder::getMerchantId, actualMerchantId);
        if (status != null) {
            wrapper.eq(AppointmentOrder::getStatus, status);
        }
        wrapper.orderByDesc(AppointmentOrder::getCreateTime);
        
        IPage<AppointmentOrder> result = this.page(orderPage, wrapper);
        
        return result.convert(this::convertToDTO);
    }

    @Override
    public IPage<OrderDTO> getPendingOrders(Page<OrderDTO> page, Long currentUserId) {
        Page<AppointmentOrder> orderPage = new Page<>(page.getCurrent(), page.getSize());
        LambdaQueryWrapper<AppointmentOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppointmentOrder::getStatus, 0);
        
        if (currentUserId != null) {
            LambdaQueryWrapper<Merchant> merchantWrapper = new LambdaQueryWrapper<>();
            merchantWrapper.eq(Merchant::getUserId, currentUserId);
            Merchant currentMerchant = merchantMapper.selectOne(merchantWrapper);
            
            if (currentMerchant != null) {
                wrapper.and(w -> w.eq(AppointmentOrder::getMerchantId, currentMerchant.getId())
                        .or().eq(AppointmentOrder::getMerchantId, 0L)
                        .or().isNull(AppointmentOrder::getMerchantId));
                wrapper.ne(AppointmentOrder::getUserId, currentUserId);
            }
        }
        
        wrapper.orderByDesc(AppointmentOrder::getCreateTime);
        
        IPage<AppointmentOrder> result = this.page(orderPage, wrapper);
        
        return result.convert(this::convertToDTO);
    }

    @Override
    public IPage<OrderDTO> getDemands(Page<OrderDTO> page, Long currentUserId) {
        Page<AppointmentOrder> orderPage = new Page<>(page.getCurrent(), page.getSize());
        LambdaQueryWrapper<AppointmentOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppointmentOrder::getStatus, 0);
        if (currentUserId != null) {
            LambdaQueryWrapper<Merchant> merchantWrapper = new LambdaQueryWrapper<>();
            merchantWrapper.eq(Merchant::getUserId, currentUserId);
            Merchant currentMerchant = merchantMapper.selectOne(merchantWrapper);
            if (currentMerchant != null) {
                wrapper.and(w -> w.eq(AppointmentOrder::getMerchantId, currentMerchant.getId())
                        .or().eq(AppointmentOrder::getDemandType, 1)
                        .or().eq(AppointmentOrder::getMerchantId, 0L)
                        .or().isNull(AppointmentOrder::getMerchantId));
                wrapper.ne(AppointmentOrder::getUserId, currentUserId);
            } else {
                wrapper.and(w -> w.eq(AppointmentOrder::getDemandType, 1).or().eq(AppointmentOrder::getMerchantId, 0L).or().isNull(AppointmentOrder::getMerchantId));
            }
        } else {
            wrapper.and(w -> w.eq(AppointmentOrder::getDemandType, 1).or().eq(AppointmentOrder::getMerchantId, 0L).or().isNull(AppointmentOrder::getMerchantId));
        }
        wrapper.orderByDesc(AppointmentOrder::getCreateTime);
        IPage<AppointmentOrder> result = this.page(orderPage, wrapper);
        return result.convert(this::convertToDTO);
    }

    @Override
    public IPage<OrderDTO> getAdminOrders(Page<OrderDTO> page, Integer status, String keyword) {
        Page<AppointmentOrder> orderPage = new Page<>(page.getCurrent(), page.getSize());
        LambdaQueryWrapper<AppointmentOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(AppointmentOrder::getStatus, status);
        }
        if (cn.hutool.core.util.StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(AppointmentOrder::getOrderNo, keyword)
                    .or().like(AppointmentOrder::getHouseAddress, keyword)
                    .or().like(AppointmentOrder::getContactPhone, keyword)
                    .or().like(AppointmentOrder::getRemark, keyword));
        }
        wrapper.orderByDesc(AppointmentOrder::getCreateTime);
        IPage<AppointmentOrder> result = this.page(orderPage, wrapper);
        return result.convert(this::convertToDTO);
    }

    @Override
    public OrderDTO acceptOrder(Long orderId, Long merchantId) {
        AppointmentOrder order = this.getById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (order.getStatus() != 0) {
            throw new IllegalArgumentException("订单状态不正确，只能接待接单订单");
        }
        if (order.getMerchantId() != null && order.getMerchantId() != 0 && !order.getMerchantId().equals(merchantId)) {
            throw new IllegalArgumentException("该订单已指定其他商家");
        }
        
        order.setMerchantId(merchantId);
        order.setStatus(1);
        this.updateById(order);
        
        return getOrderDetail(orderId);
    }

    @Override
    public OrderDTO updateOrderStatus(Long orderId, Integer status) {
        AppointmentOrder order = this.getById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        
        if (!isStatusTransitionValid(order.getStatus(), status)) {
            throw new IllegalArgumentException("订单状态流转不正确");
        }
        
        order.setStatus(status);
        this.updateById(order);
        
        return getOrderDetail(orderId);
    }

    @Override
    public OrderDTO cancelOrder(Long orderId, Long userId, Integer userRole) {
        AppointmentOrder order = this.getById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (userRole == null || (userRole != 0 && userRole != 3)) {
            if (!order.getUserId().equals(userId)) {
                throw new IllegalArgumentException("无权取消此订单");
            }
        }
        if (order.getStatus() != 0) {
            throw new IllegalArgumentException("只能取消待接单的订单");
        }
        
        order.setStatus(4);
        this.updateById(order);
        
        return getOrderDetail(orderId);
    }

    @Override
    @Transactional
    public void deleteAdminOrder(Long orderId) {
        AppointmentOrder order = this.getById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (order.getStatus() == null || (order.getStatus() != 3 && order.getStatus() != 4)) {
            throw new IllegalArgumentException("只能删除已完成或已取消的老订单");
        }
        constructionNodeMapper.delete(new LambdaQueryWrapper<com.decoration.entity.ConstructionNode>().eq(com.decoration.entity.ConstructionNode::getOrderId, orderId));
        reviewMapper.delete(new LambdaQueryWrapper<com.decoration.entity.Review>().eq(com.decoration.entity.Review::getOrderId, orderId));
        this.removeById(orderId);
    }

    private OrderDTO getOrderDetail(Long orderId) {
        AppointmentOrder order = this.getById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        return convertToDTO(order);
    }

    private OrderDTO convertToDTO(AppointmentOrder order) {
        OrderDTO dto = new OrderDTO();
        BeanUtil.copyProperties(order, dto);
        dto.setStatusName(order.getStatusName());
        
        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            dto.setUserName(user.getNickname());
            dto.setUserPhone(order.getContactPhone() != null && !order.getContactPhone().isEmpty() ? order.getContactPhone() : user.getPhone());
        }
        
        Merchant merchant = merchantMapper.selectById(order.getMerchantId());
        if (merchant != null) {
            dto.setMerchantName(merchant.getMerchantName());
        }
        
        Category category = categoryMapper.selectById(order.getCategoryId());
        if (category != null) {
            dto.setCategoryName(category.getCategoryName());
        }
        
        return dto;
    }

    private String generateOrderNo() {
        return "DA" + DateUtil.format(LocalDateTime.now(), "yyyyMMddHHmmss") + UUID.randomUUID().toString().substring(0, 6);
    }

    private boolean isStatusTransitionValid(Integer currentStatus, Integer newStatus) {
        if (currentStatus == null || newStatus == null) {
            return false;
        }
        
        switch (currentStatus) {
            case 0:
                return newStatus == 1 || newStatus == 4;
            case 1:
                return newStatus == 2 || newStatus == 4;
            case 2:
                return newStatus == 3;
            case 3:
            case 4:
                return false;
            default:
                return false;
        }
    }
    
    private LocalDateTime parseAppointmentTime(String appointmentTimeStr) {
        if (appointmentTimeStr == null || appointmentTimeStr.isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(appointmentTimeStr);
        } catch (Exception e) {
            try {
                return java.time.LocalDate.parse(appointmentTimeStr).atStartOfDay();
            } catch (Exception ex) {
                return null;
            }
        }
    }
    
    private void checkScheduleConflict(Long merchantId, LocalDateTime appointmentTime) {
        if (merchantId == null || appointmentTime == null) {
            return;
        }
        
        LocalDateTime startTime = appointmentTime.minusHours(2);
        LocalDateTime endTime = appointmentTime.plusHours(2);
        
        LambdaQueryWrapper<AppointmentOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppointmentOrder::getMerchantId, merchantId)
               .eq(AppointmentOrder::getStatus, 0)
               .ge(AppointmentOrder::getAppointmentTime, startTime)
               .le(AppointmentOrder::getAppointmentTime, endTime);
        
        Long count = this.baseMapper.selectCount(wrapper);
        if (count > 0) {
            throw new IllegalArgumentException("该时间段已被其他用户预约，请选择其他时间");
        }
    }
}
