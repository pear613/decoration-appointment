package com.decoration.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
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
import java.util.ArrayList;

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
    @Cacheable(value = "merchant", key = "'list:' + #page.current + ':' + #page.size + ':' + #status + ':' + #keyword", unless = "#result == null")
    public IPage<MerchantDTO> getMerchantList(Page<MerchantDTO> page, Integer status, String keyword) {
        Page<Merchant> merchantPage = new Page<>(page.getCurrent(), page.getSize());
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Merchant::getStatus, status);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Merchant::getMerchantName, keyword)
                    .or().like(Merchant::getPhone, keyword)
                    .or().like(Merchant::getServiceArea, keyword)
                    .or().like(Merchant::getBusinessScope, keyword));
        }
        wrapper.orderByDesc(Merchant::getCreateTime);
        
        IPage<Merchant> result = this.page(merchantPage, wrapper);

        List<MerchantDTO> records = new ArrayList<>();
        for (Merchant merchant : result.getRecords()) {
            MerchantDTO dto = convertToDTO(merchant, null);
            dto.setRating(5.0);
            dto.setReviewCount(0);
            dto.setOrderCount(0);
            dto.setAvgPrice(0.0);
            records.add(dto);
        }

        Page<MerchantDTO> dtoPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        dtoPage.setRecords(records);
        return dtoPage;
    }

    @Override
    @Transactional
    @CacheEvict(value = "merchant", allEntries = true)
    public MerchantDTO createMerchant(MerchantDTO merchantDTO) {
        if (merchantDTO == null || merchantDTO.getUserId() == null) {
            throw new IllegalArgumentException("请选择所属用户");
        }
        if (StrUtil.isBlank(merchantDTO.getMerchantName())) {
            throw new IllegalArgumentException("请输入商家名称");
        }
        User user = userMapper.selectById(merchantDTO.getUserId());
        if (user == null) {
            throw new IllegalArgumentException("所属用户不存在");
        }

        Merchant merchant = new Merchant();
        BeanUtil.copyProperties(merchantDTO, merchant);
        merchant.setStatus(merchantDTO.getStatus() == null ? 1 : merchantDTO.getStatus());
        this.save(merchant);

        if (merchant.getStatus() == 1) {
            user.setRole(2);
            userMapper.updateById(user);
        }
        return convertToDTO(merchant, user);
    }

    @Override
    @CacheEvict(value = "merchant", allEntries = true)
    public MerchantDTO updateMerchant(Long id, MerchantDTO merchantDTO) {
        Merchant merchant = this.getById(id);
        if (merchant == null) {
            throw new IllegalArgumentException("商家不存在");
        }
        copyEditableFields(merchant, merchantDTO, true);
        this.updateById(merchant);
        User user = userMapper.selectById(merchant.getUserId());
        return convertToDTO(merchant, user);
    }

    @Override
    @CacheEvict(value = "merchant", allEntries = true)
    public MerchantDTO updateMyMerchant(Long userId, MerchantDTO merchantDTO) {
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getUserId, userId);
        Merchant merchant = this.getOne(wrapper);
        if (merchant == null) {
            throw new IllegalArgumentException("商家不存在");
        }
        copyEditableFields(merchant, merchantDTO, false);
        this.updateById(merchant);
        User user = userMapper.selectById(userId);
        return convertToDTO(merchant, user);
    }

    private void copyEditableFields(Merchant merchant, MerchantDTO merchantDTO, boolean includeAdminFields) {
        if (StrUtil.isNotBlank(merchantDTO.getMerchantName())) merchant.setMerchantName(merchantDTO.getMerchantName());
        if (StrUtil.isNotBlank(merchantDTO.getPhone())) merchant.setPhone(merchantDTO.getPhone());
        if (StrUtil.isNotBlank(merchantDTO.getLicenseNo())) merchant.setLicenseNo(merchantDTO.getLicenseNo());
        if (StrUtil.isNotBlank(merchantDTO.getLicenseImg())) merchant.setLicenseImg(merchantDTO.getLicenseImg());
        if (StrUtil.isNotBlank(merchantDTO.getQualificationImgs())) merchant.setQualificationImgs(merchantDTO.getQualificationImgs());
        if (merchantDTO.getYears() != null) merchant.setYears(merchantDTO.getYears());
        if (StrUtil.isNotBlank(merchantDTO.getBusinessScope())) merchant.setBusinessScope(merchantDTO.getBusinessScope());
        if (StrUtil.isNotBlank(merchantDTO.getServiceArea())) merchant.setServiceArea(merchantDTO.getServiceArea());
        if (StrUtil.isNotBlank(merchantDTO.getDescription())) merchant.setDescription(merchantDTO.getDescription());
        if (includeAdminFields && merchantDTO.getStatus() != null) merchant.setStatus(merchantDTO.getStatus());
    }

    private double calculateSortScore(MerchantDTO dto) {
        double rating = dto.getRating() == null ? 5.0 : dto.getRating();
        double reviewScore = Math.min(dto.getReviewCount() == null ? 0 : dto.getReviewCount(), 50) / 50.0 * 20;
        double orderScore = Math.min(dto.getOrderCount() == null ? 0 : dto.getOrderCount(), 100) / 100.0 * 15;
        double yearScore = Math.min(dto.getYears() == null ? 0 : dto.getYears(), 10) / 10.0 * 10;
        double profileScore = (StrUtil.isNotBlank(dto.getBusinessScope()) ? 3 : 0) + (StrUtil.isNotBlank(dto.getDescription()) ? 2 : 0);
        return rating * 10 + reviewScore + orderScore + yearScore + profileScore;
    }

    private void calculateMerchantStats(MerchantDTO dto, Long merchantId) {
        LambdaQueryWrapper<Review> reviewWrapper = new LambdaQueryWrapper<>();
        reviewWrapper.eq(Review::getMerchantId, merchantId);
        reviewWrapper.eq(Review::getStatus, 1);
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
    @CacheEvict(value = "merchant", allEntries = true)
    public void audit(Long id, Integer status, String rejectReason) {
        Merchant merchant = this.getById(id);
        if (merchant == null) {
            throw new IllegalArgumentException("商家不存在");
        }
        if (status == null || (status != 1 && status != 2)) {
            throw new IllegalArgumentException("审核状态不正确");
        }
        if (status == 2 && StrUtil.isBlank(rejectReason)) {
            throw new IllegalArgumentException("请填写驳回原因");
        }
        
        merchant.setStatus(status);
        if (status == 2) {
            merchant.setRejectReason(rejectReason);
        } else {
            merchant.setRejectReason(null);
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
    @Transactional
    @CacheEvict(value = "merchant", allEntries = true)
    public void deleteMerchant(Long id) {
        Merchant merchant = this.getById(id);
        if (merchant == null) {
            throw new IllegalArgumentException("商家不存在");
        }

        Long activeOrderCount = appointmentOrderMapper.selectCount(new LambdaQueryWrapper<AppointmentOrder>()
                .eq(AppointmentOrder::getMerchantId, id)
                .in(AppointmentOrder::getStatus, 0, 1, 2));
        if (activeOrderCount != null && activeOrderCount > 0) {
            throw new IllegalArgumentException("该商家还有未完成订单，不能删除");
        }

        this.removeById(id);

        User user = userMapper.selectById(merchant.getUserId());
        if (user != null && user.getRole() != null && user.getRole() == 2) {
            user.setRole(1);
            userMapper.updateById(user);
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
