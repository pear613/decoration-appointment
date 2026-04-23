package com.decoration.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.decoration.dto.StatsItemDTO;
import com.decoration.dto.StatsOverviewDTO;
import com.decoration.entity.*;
import com.decoration.mapper.*;
import com.decoration.service.StatsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class StatsServiceImpl implements StatsService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private MerchantMapper merchantMapper;

    @Autowired
    private AppointmentOrderMapper orderMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    @Cacheable(value = "stats", key = "'overview'", unless = "#result == null")
    public StatsOverviewDTO getOverview() {
        StatsOverviewDTO dto = new StatsOverviewDTO();

        dto.setTotalUsers(userMapper.selectCount(null));
        dto.setTotalMerchants(merchantMapper.selectCount(new LambdaQueryWrapper<Merchant>().eq(Merchant::getStatus, 1)));
        
        LambdaQueryWrapper<AppointmentOrder> orderWrapper = new LambdaQueryWrapper<>();
        dto.setTotalOrders(orderMapper.selectCount(orderWrapper));
        dto.setPendingOrders(orderMapper.selectCount(new LambdaQueryWrapper<AppointmentOrder>().eq(AppointmentOrder::getStatus, 0)));
        dto.setCompletedOrders(orderMapper.selectCount(new LambdaQueryWrapper<AppointmentOrder>().eq(AppointmentOrder::getStatus, 3)));

        Double avgRating = reviewMapper.selectAvgRating();
        dto.setAvgRating(avgRating != null ? avgRating : 0.0);

        dto.setOrderTrend(getOrderStatsByDate(null, null));
        dto.setCategoryStats(getOrderStatsByCategory());

        return dto;
    }

    @Override
    public List<StatsItemDTO> getOrderStatsByDate(String startDate, String endDate) {
        LocalDateTime start = startDate != null ? LocalDate.parse(startDate).atStartOfDay() : LocalDate.now().minusDays(30).atStartOfDay();
        LocalDateTime end = endDate != null ? LocalDate.parse(endDate).atTime(23, 59, 59) : LocalDateTime.now();

        LambdaQueryWrapper<AppointmentOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.between(AppointmentOrder::getCreateTime, start, end);
        List<AppointmentOrder> orders = orderMapper.selectList(wrapper);

        Map<String, Long> grouped = orders.stream()
                .collect(Collectors.groupingBy(
                        order -> order.getCreateTime().toLocalDate().format(DateTimeFormatter.ofPattern("MM-dd")),
                        Collectors.counting()
                ));

        return grouped.entrySet().stream()
                .map(e -> {
                    StatsItemDTO item = new StatsItemDTO();
                    item.setName(e.getKey());
                    item.setValue(e.getValue());
                    return item;
                })
                .sorted(Comparator.comparing(StatsItemDTO::getName))
                .collect(Collectors.toList());
    }

    @Override
    public List<StatsItemDTO> getOrderStatsByMerchant() {
        LambdaQueryWrapper<AppointmentOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppointmentOrder::getStatus, 3);
        List<AppointmentOrder> orders = orderMapper.selectList(wrapper);

        return orders.stream()
                .collect(Collectors.groupingBy(AppointmentOrder::getMerchantId, Collectors.counting()))
                .entrySet().stream()
                .map(e -> {
                    StatsItemDTO item = new StatsItemDTO();
                    Merchant merchant = merchantMapper.selectById(e.getKey());
                    item.setName(merchant != null ? merchant.getMerchantName() : "未知");
                    item.setValue(e.getValue());
                    return item;
                })
                .sorted(Comparator.comparing(StatsItemDTO::getValue).reversed())
                .limit(10)
                .collect(Collectors.toList());
    }

    @Override
    public List<StatsItemDTO> getOrderStatsByCategory() {
        LambdaQueryWrapper<AppointmentOrder> wrapper = new LambdaQueryWrapper<>();
        List<AppointmentOrder> orders = orderMapper.selectList(wrapper);

        return orders.stream()
                .collect(Collectors.groupingBy(AppointmentOrder::getCategoryId, Collectors.counting()))
                .entrySet().stream()
                .map(e -> {
                    StatsItemDTO item = new StatsItemDTO();
                    Category category = categoryMapper.selectById(e.getKey());
                    item.setName(category != null ? category.getCategoryName() : "未知");
                    item.setValue(e.getValue());
                    return item;
                })
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Long> getUserStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", userMapper.selectCount(null));
        
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getRole, 1);
        stats.put("normal", userMapper.selectCount(wrapper));
        
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getRole, 2);
        stats.put("merchant", userMapper.selectCount(wrapper));
        
        return stats;
    }

    @Override
    public Map<String, Long> getMerchantStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", merchantMapper.selectCount(null));
        
        LambdaQueryWrapper<Merchant> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getStatus, 0);
        stats.put("pending", merchantMapper.selectCount(wrapper));
        
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getStatus, 1);
        stats.put("approved", merchantMapper.selectCount(wrapper));
        
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Merchant::getStatus, 2);
        stats.put("rejected", merchantMapper.selectCount(wrapper));
        
        return stats;
    }
}
