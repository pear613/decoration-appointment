package com.decoration.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.decoration.common.PageResult;
import com.decoration.common.Result;
import com.decoration.dto.ReviewDTO;
import com.decoration.service.ReviewService;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/review")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @PostMapping
    public Result<ReviewDTO> addReview(HttpServletRequest request, @RequestBody ReviewDTO reviewDTO) {
        Long userId = getUserId(request);
        ReviewDTO result = reviewService.addReview(userId, reviewDTO);
        return Result.success(result);
    }

    @PutMapping("/{id}/reply")
    public Result<ReviewDTO> reply(HttpServletRequest request, @PathVariable Long id, @RequestParam String reply) {
        Long userId = getUserId(request);
        ReviewDTO result = reviewService.reply(userId, id, reply);
        return Result.success(result);
    }

    @GetMapping("/merchant/list")
    public Result<PageResult<ReviewDTO>> getMerchantReviews(
            @RequestParam(required = false) String merchantId,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        Long mId = null;
        if (merchantId != null && !merchantId.isEmpty() && !"null".equals(merchantId) && !"undefined".equals(merchantId)) {
            try { mId = Long.parseLong(merchantId); } catch (Exception e) {}
        }
        Page<ReviewDTO> page = new Page<>(current, size);
        IPage<ReviewDTO> result = reviewService.getMerchantReviews(page, mId);
        PageResult<ReviewDTO> pageResult = new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
        return Result.success(pageResult);
    }

    @GetMapping("/order/list")
    public Result<PageResult<ReviewDTO>> getOrderReviews(
            @RequestParam(required = false) String orderId,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        Long oId = null;
        if (orderId != null && !orderId.isEmpty() && !"null".equals(orderId) && !"undefined".equals(orderId)) {
            try { oId = Long.parseLong(orderId); } catch (Exception e) {}
        }
        Page<ReviewDTO> page = new Page<>(current, size);
        IPage<ReviewDTO> result = reviewService.getOrderReviews(page, oId);
        PageResult<ReviewDTO> pageResult = new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
        return Result.success(pageResult);
    }

    @GetMapping("/my/list")
    public Result<PageResult<ReviewDTO>> getMyReviews(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size) {
        Long userId = getUserId(request);
        if (userId == null) {
            return Result.error(401, "请先登录");
        }
        Page<ReviewDTO> page = new Page<>(current, size);
        IPage<ReviewDTO> result = reviewService.getUserReviews(page, userId);
        PageResult<ReviewDTO> pageResult = new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
        return Result.success(pageResult);
    }

    @GetMapping("/admin/list")
    public Result<PageResult<ReviewDTO>> getAdminReviews(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        Page<ReviewDTO> page = new Page<>(current, size);
        IPage<ReviewDTO> result = reviewService.getAdminReviews(page, status, keyword);
        PageResult<ReviewDTO> pageResult = new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
        return Result.success(pageResult);
    }

    @PutMapping("/{id}/audit")
    public Result<ReviewDTO> auditReview(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Integer status = Integer.valueOf(params.get("status").toString());
        String reason = params.get("reason") == null ? null : params.get("reason").toString();
        ReviewDTO result = reviewService.auditReview(id, status, reason);
        return Result.success(result);
    }

    private Long getUserId(HttpServletRequest request) {
        String userIdStr = request.getHeader("X-User-Id");
        if (userIdStr == null || userIdStr.isEmpty() || "undefined".equals(userIdStr) || "null".equals(userIdStr)) {
            return 1L;
        }
        try {
            return Long.parseLong(userIdStr);
        } catch (NumberFormatException e) {
            return 1L;
        }
    }
}
