package com.decoration.dto;

import java.time.LocalDateTime;
import java.util.List;

public class CategoryDTO {
    private Long id;
    private Long parentId;
    private String categoryName;
    private Integer categoryType;
    private String categoryTypeName;
    private Integer sortOrder;
    private Integer status;
    private String statusName;
    private LocalDateTime createTime;
    private List<CategoryDTO> children;
    private Integer matchScore;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getParentId() { return parentId; }
    public void setParentId(Long parentId) { this.parentId = parentId; }
    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }
    public Integer getCategoryType() { return categoryType; }
    public void setCategoryType(Integer categoryType) { this.categoryType = categoryType; }
    public String getCategoryTypeName() { return categoryTypeName; }
    public void setCategoryTypeName(String categoryTypeName) { this.categoryTypeName = categoryTypeName; }
    public Integer getSortOrder() { return sortOrder; }
    public void setSortOrder(Integer sortOrder) { this.sortOrder = sortOrder; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public String getStatusName() { return statusName; }
    public void setStatusName(String statusName) { this.statusName = statusName; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public List<CategoryDTO> getChildren() { return children; }
    public void setChildren(List<CategoryDTO> children) { this.children = children; }
    public Integer getMatchScore() { return matchScore; }
    public void setMatchScore(Integer matchScore) { this.matchScore = matchScore; }
}
