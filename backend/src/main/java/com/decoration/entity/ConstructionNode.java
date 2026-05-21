package com.decoration.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;

@TableName("construction_node")
public class ConstructionNode implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private String nodeName;
    private Integer nodeStage;
    private Integer status;
    private String images;
    private String remark;
    private String rejectReason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private LocalDateTime verifyTime;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getNodeName() { return nodeName; }
    public void setNodeName(String nodeName) { this.nodeName = nodeName; }
    public Integer getNodeStage() { return nodeStage; }
    public void setNodeStage(Integer nodeStage) { this.nodeStage = nodeStage; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getImages() { return images; }
    public void setImages(String images) { this.images = images; }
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

    public String getNodeStageName() {
        switch (nodeStage) {
            case 1: return "拆除阶段";
            case 2: return "水电阶段";
            case 3: return "瓦工阶段";
            case 4: return "木工阶段";
            case 5: return "油漆阶段";
            default: return "未知";
        }
    }

    public String getStatusName() {
        switch (status) {
            case 0: return "待施工";
            case 1: return "待用户验收";
            case 2: return "已完成";
            case 3: return "已驳回";
            default: return "未知";
        }
    }
}
