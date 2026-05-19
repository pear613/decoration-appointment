package com.decoration.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.decoration.dto.MerchantDTO;
import com.decoration.entity.Merchant;

import java.util.List;

public interface MerchantService extends IService<Merchant> {
    MerchantDTO apply(Long userId, MerchantDTO merchantDTO);
    MerchantDTO getMyMerchant(Long userId);
    MerchantDTO getMerchantById(Long id);
    IPage<MerchantDTO> getMerchantList(Page<MerchantDTO> page, Integer status, String keyword);
    void audit(Long id, Integer status, String rejectReason);
    List<MerchantDTO> getAllActiveMerchants();
}
