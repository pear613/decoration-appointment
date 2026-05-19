package com.decoration.dto;

import javax.validation.constraints.*;
import java.math.BigDecimal;

public class OrderCreateRequest {
    private Long merchantId;
    @NotNull(message = "分类ID不能为空")
    private Long categoryId;
    @NotBlank(message = "房屋地址不能为空")
    @Size(min = 1, max = 100, message = "房屋地址长度不符合要求")
    private String houseAddress;
    @NotNull(message = "房屋面积不能为空")
    @Min(value = 1, message = "房屋面积必须大于0")
    @Max(value = 1000, message = "房屋面积不能超过1000")
    private BigDecimal houseArea;
    private BigDecimal budgetMin;
    private BigDecimal budgetMax;
    private String appointmentTime;
    private String contactPhone;
    private String remark;

    public Long getMerchantId() { return merchantId; }
    public void setMerchantId(Long merchantId) { this.merchantId = merchantId; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getHouseAddress() { return houseAddress; }
    public void setHouseAddress(String houseAddress) { this.houseAddress = houseAddress; }
    public BigDecimal getHouseArea() { return houseArea; }
    public void setHouseArea(BigDecimal houseArea) { this.houseArea = houseArea; }
    public BigDecimal getBudgetMin() { return budgetMin; }
    public void setBudgetMin(BigDecimal budgetMin) { this.budgetMin = budgetMin; }
    public BigDecimal getBudgetMax() { return budgetMax; }
    public void setBudgetMax(BigDecimal budgetMax) { this.budgetMax = budgetMax; }
    public String getAppointmentTime() { return appointmentTime; }
    public void setAppointmentTime(String appointmentTime) { this.appointmentTime = appointmentTime; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
