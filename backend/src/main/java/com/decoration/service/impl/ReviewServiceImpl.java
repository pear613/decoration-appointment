package com.decoration.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.decoration.dto.ReviewDTO;
import com.decoration.entity.AppointmentOrder;
import com.decoration.entity.Merchant;
import com.decoration.entity.Review;
import com.decoration.entity.User;
import com.decoration.mapper.AppointmentOrderMapper;
import com.decoration.mapper.MerchantMapper;
import com.decoration.mapper.ReviewMapper;
import com.decoration.mapper.UserMapper;
import com.decoration.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class ReviewServiceImpl extends ServiceImpl<ReviewMapper, Review> implements ReviewService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MerchantMapper merchantMapper;

    @Autowired
    private AppointmentOrderMapper orderMapper;

    @Override
    @Transactional
    public ReviewDTO addReview(Long userId, ReviewDTO reviewDTO) {
        AppointmentOrder order = orderMapper.selectById(reviewDTO.getOrderId());
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权评价此订单");
        }
        if (order.getStatus() != 3) {
            throw new IllegalArgumentException("只能评价已完成的订单");
        }

        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getOrderId, reviewDTO.getOrderId());
        long count = this.count(wrapper);
        if (count > 0) {
            throw new IllegalArgumentException("此订单已评价");
        }

        Review review = new Review();
        BeanUtil.copyProperties(reviewDTO, review);
        review.setUserId(userId);
        review.setMerchantId(order.getMerchantId());
        review.setStatus(1);
        this.save(review);

        order.setStatus(3);
        orderMapper.updateById(order);

        return getReviewDetail(review.getId());
    }

    @Override
    public ReviewDTO reply(Long merchantId, Long reviewId, String reply) {
        Review review = this.getById(reviewId);
        if (review == null) {
            throw new IllegalArgumentException("评价不存在");
        }
        if (!review.getMerchantId().equals(merchantId)) {
            throw new IllegalArgumentException("无权回复此评价");
        }

        review.setReply(reply);
        review.setReplyTime(LocalDateTime.now());
        this.updateById(review);

        return getReviewDetail(reviewId);
    }

    @Override
    public IPage<ReviewDTO> getMerchantReviews(Page<ReviewDTO> page, Long merchantId) {
        Page<Review> reviewPage = new Page<>(page.getCurrent(), page.getSize());
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getMerchantId, merchantId);
        wrapper.eq(Review::getStatus, 1);
        wrapper.orderByDesc(Review::getCreateTime);

        IPage<Review> result = this.page(reviewPage, wrapper);
        return result.convert(this::convertToDTO);
    }

    @Override
    public IPage<ReviewDTO> getAdminReviews(Page<ReviewDTO> page, Integer status, String keyword) {
        Page<Review> reviewPage = new Page<>(page.getCurrent(), page.getSize());
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Review::getStatus, status);
        }
        if (cn.hutool.core.util.StrUtil.isNotBlank(keyword)) {
            wrapper.like(Review::getContent, keyword);
        }
        wrapper.orderByDesc(Review::getCreateTime);
        IPage<Review> result = this.page(reviewPage, wrapper);
        return result.convert(this::convertToDTO);
    }

    @Override
    public IPage<ReviewDTO> getUserReviews(Page<ReviewDTO> page, Long userId) {
        Page<Review> reviewPage = new Page<>(page.getCurrent(), page.getSize());
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getUserId, userId);
        wrapper.orderByDesc(Review::getCreateTime);
        IPage<Review> result = this.page(reviewPage, wrapper);
        return result.convert(this::convertToDTO);
    }

    @Override
    public ReviewDTO auditReview(Long id, Integer status, String reason) {
        Review review = this.getById(id);
        if (review == null) {
            throw new IllegalArgumentException("评价不存在");
        }
        if (status == null || (status != 1 && status != 2)) {
            throw new IllegalArgumentException("审核状态不正确");
        }
        review.setStatus(status);
        review.setAuditReason(reason);
        this.updateById(review);
        return getReviewDetail(id);
    }

    @Override
    public IPage<ReviewDTO> getOrderReviews(Page<ReviewDTO> page, Long orderId) {
        Page<Review> reviewPage = new Page<>(page.getCurrent(), page.getSize());
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getOrderId, orderId);
        wrapper.eq(Review::getStatus, 1);

        IPage<Review> result = this.page(reviewPage, wrapper);
        return result.convert(this::convertToDTO);
    }

    private ReviewDTO getReviewDetail(Long id) {
        Review review = this.getById(id);
        if (review == null) {
            throw new IllegalArgumentException("评价不存在");
        }
        return convertToDTO(review);
    }

    private ReviewDTO convertToDTO(Review review) {
        ReviewDTO dto = new ReviewDTO();
        BeanUtil.copyProperties(review, dto);
        dto.setStatusName(getStatusName(review.getStatus()));

        User user = userMapper.selectById(review.getUserId());
        if (user != null) {
            dto.setUserName(user.getNickname());
            dto.setUserAvatar(user.getAvatar());
        }

        Merchant merchant = merchantMapper.selectById(review.getMerchantId());
        if (merchant != null) {
            dto.setMerchantName(merchant.getMerchantName());
        }

        AppointmentOrder order = orderMapper.selectById(review.getOrderId());
        if (order != null) {
            dto.setOrderNo(order.getOrderNo());
        }

        return dto;
    }

    private String getStatusName(Integer status) {
        if (status == null) return "待审核";
        switch (status) {
            case 1: return "已通过";
            case 2: return "已下架";
            default: return "待审核";
        }
    }
}
