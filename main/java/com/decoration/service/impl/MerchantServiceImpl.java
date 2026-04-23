package com.decoration.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.decoration.dto.MerchantDTO;
import com.decoration.dto.UserDTO;
import com.decoration.entity.Merchant;
import com.decoration.entity.User;
import com.decoration.entity.Review;
import com.decoration.entity.AppointmentOrder;
import com.decoration.mapper.MerchantMapper;
import com.decoration.mapper.UserMapper;
import com.decoration.mapper.ReviewMapper;
import com.decoration.mapper.AppointmentOrderMapper;
import com.decoration.service.MerchantService;
import com.decoration.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MerchantServiceImpl extends ServiceImpl<MerchantMapper, Merchant> implements MerchantService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private UserService userService;

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private AppointmentOrderMapper appointmentOrderMapper;

    @Override
    @Transactional
    public MerchantDTO apply(Long userId, MerchantDTO merchantDTO) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getUserId, userId);
        Merchant existMerchant = this.getOne(wrapper);

        if (existMerchant != null) {
            throw new IllegalArgumentException("您已提交过申请，请等待审核");
        }

        Merchant merchant = new Merchant();
        BeanUtil.copyProperties(merchantDTO, merchant);
        merchant.setUserId(userId);
        merchant.setStatus(0);
        this.save(merchant);

        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setRole(1);
            userMapper.updateById(user);
        }

        return convertToDTO(merchant, user);
    }

    @Override
    public MerchantDTO getMyMerchant(Long userId) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getUserId, userId);
        Merchant merchant = this.getOne(wrapper);
        
        if (merchant == null) {
            return null;
        }
        
        User user = userMapper.selectById(userId);
        return convertToDTO(merchant, user);
    }

    @Override
    @Cacheable(value = "merchant", key = "#id", unless = "#result == null")
    public MerchantDTO getMerchantById(Long id) {
        Merchant merchant = this.getById(id);
        if (merchant == null) {
            throw new IllegalArgumentException("商家不存在");
        }
        User user = userMapper.selectById(merchant.getUserId());
        MerchantDTO dto = convertToDTO(merchant, user);
        calculateMerchantStats(dto, merchant.getId());
        return dto;
    }

    @Override
    public IPage<MerchantDTO> getMerchantList(Page<MerchantDTO> page, Integer status) {
        Page<Merchant> merchantPage = new Page<>(page.getCurrent(), page.getSize());
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Merchant::getStatus, status);
        }
        wrapper.orderByDesc(Merchant::getCreateTime);
        
        IPage<Merchant> result = this.page(merchantPage, wrapper);
        
        return result.convert(merchant -> {
            User user = userMapper.selectById(merchant.getUserId());
            MerchantDTO dto = convertToDTO(merchant, user);
            if (user != null) {
                dto.setUserName(user.getNickname());
            }
            calculateMerchantStats(dto, merchant.getId());
            return dto;
        });
    }

    private void calculateMerchantStats(MerchantDTO dto, Long merchantId) {
        LambdaQueryWrapper<Review> reviewWrapper = new LambdaQueryWrapper<>();
        reviewWrapper.eq(Review::getMerchantId, merchantId);
        List<Review> reviews = reviewMapper.selectList(reviewWrapper);
        
        if (reviews != null && !reviews.isEmpty()) {
            double totalRating = reviews.stream().mapToDouble(r -> r.getRating() != null ? r.getRating().doubleValue() : 0).sum();
            dto.setRating(Math.round(totalRating / reviews.size() * 10) / 10.0);
            dto.setReviewCount(reviews.size());
        } else {
            dto.setRating(5.0);
            dto.setReviewCount(0);
        }
        
        LambdaQueryWrapper<AppointmentOrder> orderWrapper = new LambdaQueryWrapper<>();
        orderWrapper.eq(AppointmentOrder::getMerchantId, merchantId);
        orderWrapper.isNotNull(AppointmentOrder::getTotalPrice);
        List<AppointmentOrder> orders = appointmentOrderMapper.selectList(orderWrapper);
        Long orderCount = appointmentOrderMapper.selectCount(new LambdaQueryWrapper<AppointmentOrder>().eq(AppointmentOrder::getMerchantId, merchantId));
        dto.setOrderCount(orderCount.intValue());
        
        if (orders != null && !orders.isEmpty()) {
            double totalPrice = orders.stream()
                .filter(o -> o.getTotalPrice() != null)
                .mapToDouble(o -> o.getTotalPrice().doubleValue())
                .sum();
            dto.setAvgPrice(Math.round(totalPrice / orders.size() * 100) / 100.0);
        } else {
            dto.setAvgPrice(0.0);
        }
    }

    @Override
    @CacheEvict(value = "merchant", key = "#id")
    public void audit(Long id, Integer status, String rejectReason) {
        Merchant merchant = this.getById(id);
        if (merchant == null) {
            throw new IllegalArgumentException("商家不存在");
        }
        
        merchant.setStatus(status);
        if (status == 2) {
            merchant.setRejectReason(rejectReason);
        }
        
        this.updateById(merchant);

        if (status == 1) {
            User user = userMapper.selectById(merchant.getUserId());
            if (user != null) {
                user.setRole(2);
                userMapper.updateById(user);
            }
        }
    }

    @Override
    public List<MerchantDTO> getAllActiveMerchants() {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getStatus, 1);
        
        List<Merchant> merchants = this.list(wrapper);
        
        return merchants.stream().map(merchant -> {
            User user = userMapper.selectById(merchant.getUserId());
            MerchantDTO dto = convertToDTO(merchant, user);
            calculateMerchantStats(dto, merchant.getId());
            return dto;
        }).collect(java.util.stream.Collectors.toList());
    }

    private MerchantDTO convertToDTO(Merchant merchant, User user) {
        MerchantDTO dto = new MerchantDTO();
        BeanUtil.copyProperties(merchant, dto);
        dto.setStatusName(merchant.getStatusName());
        if (user != null) {
            dto.setNickname(user.getNickname());
            dto.setAvatar(user.getAvatar());
        }
        return dto;
    }
}
