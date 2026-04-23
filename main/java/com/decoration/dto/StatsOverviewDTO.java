package com.decoration.dto;

import java.util.List;

public class StatsOverviewDTO {
    private Long totalUsers;
    private Long totalMerchants;
    private Long totalOrders;
    private Long pendingOrders;
    private Long completedOrders;
    private Double avgRating;
    private List<StatsItemDTO> orderTrend;
    private List<StatsItemDTO> categoryStats;

    public Long getTotalUsers() { return totalUsers; }
    public void setTotalUsers(Long totalUsers) { this.totalUsers = totalUsers; }
    public Long getTotalMerchants() { return totalMerchants; }
    public void setTotalMerchants(Long totalMerchants) { this.totalMerchants = totalMerchants; }
    public Long getTotalOrders() { return totalOrders; }
    public void setTotalOrders(Long totalOrders) { this.totalOrders = totalOrders; }
    public Long getPendingOrders() { return pendingOrders; }
    public void setPendingOrders(Long pendingOrders) { this.pendingOrders = pendingOrders; }
    public Long getCompletedOrders() { return completedOrders; }
    public void setCompletedOrders(Long completedOrders) { this.completedOrders = completedOrders; }
    public Double getAvgRating() { return avgRating; }
    public void setAvgRating(Double avgRating) { this.avgRating = avgRating; }
    public List<StatsItemDTO> getOrderTrend() { return orderTrend; }
    public void setOrderTrend(List<StatsItemDTO> orderTrend) { this.orderTrend = orderTrend; }
    public List<StatsItemDTO> getCategoryStats() { return categoryStats; }
    public void setCategoryStats(List<StatsItemDTO> categoryStats) { this.categoryStats = categoryStats; }
}
