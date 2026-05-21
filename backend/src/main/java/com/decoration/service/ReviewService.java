package com.decoration.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.decoration.dto.ReviewDTO;
import com.decoration.entity.Review;

public interface ReviewService extends IService<Review> {
    ReviewDTO addReview(Long userId, ReviewDTO reviewDTO);
    ReviewDTO reply(Long merchantId, Long reviewId, String reply);
    IPage<ReviewDTO> getMerchantReviews(Page<ReviewDTO> page, Long merchantId);
    IPage<ReviewDTO> getOrderReviews(Page<ReviewDTO> page, Long orderId);
    IPage<ReviewDTO> getUserReviews(Page<ReviewDTO> page, Long userId);
    IPage<ReviewDTO> getAdminReviews(Page<ReviewDTO> page, Integer status, String keyword);
    ReviewDTO auditReview(Long id, Integer status, String reason);
}
