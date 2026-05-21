package com.decoration.dto;

import java.time.LocalDateTime;
import java.util.List;

public class ConstructionNodeDTO {
    private Long id;
    private Long orderId;
    private String orderNo;
    private String nodeName;
    private Integer nodeStage;
    private String nodeStageName;
    private Integer status;
    private String statusName;
    private List<String> images;
    private String imagesJson;
    private String remark;
    private String rejectReason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime verifyTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getOrderNo() { return orderNo; }
    public void setOrderNo(String orderNo) { this.orderNo = orderNo; }
    public String getNodeName() { return nodeName; }
    public void setNodeName(String nodeName) { this.nodeName = nodeName; }
    public Integer getNodeStage() { return nodeStage; }
    public void setNodeStage(Integer nodeStage) { this.nodeStage = nodeStage; }
    public String getNodeStageName() { return nodeStageName; }
    public void setNodeStageName(String nodeStageName) { this.nodeStageName = nodeStageName; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getStatusName() { return statusName; }
    public void setStatusName(String statusName) { this.statusName = statusName; }
    public List<String> getImages() { return images; }
    public void setImages(List<String> images) { this.images = images; }
    public String getImagesJson() { return imagesJson; }
    public void setImagesJson(String imagesJson) { this.imagesJson = imagesJson; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public LocalDateTime getUpdateTime() { return updateTime; }
    public void setUpdateTime(LocalDateTime updateTime) { this.updateTime = updateTime; }
    public LocalDateTime getVerifyTime() { return verifyTime; }
    public void setVerifyTime(LocalDateTime verifyTime) { this.verifyTime = verifyTime; }
}
