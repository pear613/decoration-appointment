package com.decoration.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.decoration.common.PageResult;
import com.decoration.common.Result;
import com.decoration.dto.MerchantDTO;
import com.decoration.service.MerchantService;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/merchant")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    @PostMapping("/apply")
    public Result<MerchantDTO> apply(HttpServletRequest request, @RequestBody MerchantDTO merchantDTO) {
        Long userId = getUserId(request);
        MerchantDTO result = merchantService.apply(userId, merchantDTO);
        return Result.success(result);
    }

    @GetMapping("/my")
    public Result<MerchantDTO> getMyMerchant(HttpServletRequest request) {
        Long userId = getUserId(request);
        MerchantDTO result = merchantService.getMyMerchant(userId);
        return Result.success(result);
    }

    @PutMapping("/my")
    public Result<MerchantDTO> updateMyMerchant(HttpServletRequest request, @RequestBody MerchantDTO merchantDTO) {
        Long userId = getUserId(request);
        MerchantDTO result = merchantService.updateMyMerchant(userId, merchantDTO);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<MerchantDTO> getMerchantById(@PathVariable Long id) {
        MerchantDTO result = merchantService.getMerchantById(id);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<PageResult<MerchantDTO>> getMerchantList(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        Page<MerchantDTO> page = new Page<>(current, size);
        IPage<MerchantDTO> result = merchantService.getMerchantList(page, status, keyword);
        PageResult<MerchantDTO> pageResult = new PageResult<>(result.getTotal(), result.getRecords(), result.getCurrent(), result.getSize());
        return Result.success(pageResult);
    }

    @PutMapping("/audit")
    public Result<Void> audit(@RequestBody Map<String, Object> params) {
        Object idObj = params.get("id");
        Object statusObj = params.get("status");
        String rejectReason = (String) params.get("rejectReason");
        
        Long merchantId = null;
        Integer statusVal = null;
        
        if (idObj != null) {
            try { merchantId = Long.parseLong(idObj.toString()); } catch (Exception e) {}
        }
        if (statusObj != null) {
            try { statusVal = Integer.parseInt(statusObj.toString()); } catch (Exception e) {}
        }
        
        merchantService.audit(merchantId, statusVal, rejectReason);
        return Result.success();
    }

    @PostMapping("/admin")
    public Result<MerchantDTO> createMerchant(@RequestBody MerchantDTO merchantDTO) {
        MerchantDTO result = merchantService.createMerchant(merchantDTO);
        return Result.success(result);
    }

    @PutMapping("/admin/{id}")
    public Result<MerchantDTO> updateMerchant(@PathVariable Long id, @RequestBody MerchantDTO merchantDTO) {
        MerchantDTO result = merchantService.updateMerchant(id, merchantDTO);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteMerchant(@PathVariable Long id) {
        merchantService.deleteMerchant(id);
        return Result.success();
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
