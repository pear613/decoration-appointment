package com.decoration.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.decoration.dto.CategoryDTO;
import com.decoration.entity.Category;
import com.decoration.mapper.CategoryMapper;
import com.decoration.service.CategoryService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Override
    @Cacheable(value = "category", key = "'list:' + #categoryType", unless = "#result.isEmpty()")
    public List<CategoryDTO> getCategoryList(Integer categoryType) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1);
        if (categoryType != null) {
            wrapper.eq(Category::getCategoryType, categoryType);
        }
        wrapper.orderByAsc(Category::getSortOrder);
        
        List<Category> categories = this.list(wrapper);
        return categories.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    public List<CategoryDTO> getAdminCategoryList(Integer categoryType, String keyword) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        if (categoryType != null) {
            wrapper.eq(Category::getCategoryType, categoryType);
        }
        if (cn.hutool.core.util.StrUtil.isNotBlank(keyword)) {
            wrapper.like(Category::getCategoryName, keyword);
        }
        wrapper.orderByAsc(Category::getSortOrder);
        return this.list(wrapper).stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    @Override
    public CategoryDTO getCategoryById(Long id) {
        Category category = this.getById(id);
        if (category == null) {
            throw new IllegalArgumentException("品类不存在");
        }
        return convertToDTO(category);
    }

    @Override
    @CacheEvict(value = "category", allEntries = true)
    public CategoryDTO addCategory(CategoryDTO categoryDTO) {
        Category category = new Category();
        BeanUtil.copyProperties(categoryDTO, category);
        this.save(category);
        return convertToDTO(category);
    }

    @Override
    @CacheEvict(value = "category", allEntries = true)
    public CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO) {
        Category category = this.getById(id);
        if (category == null) {
            throw new IllegalArgumentException("品类不存在");
        }
        
        BeanUtil.copyProperties(categoryDTO, category);
        this.updateById(category);
        return convertToDTO(category);
    }

    @Override
    @CacheEvict(value = "category", allEntries = true)
    public void deleteCategory(Long id) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getParentId, id);
        long count = this.count(wrapper);
        if (count > 0) {
            throw new IllegalArgumentException("该品类下有子品类，无法删除");
        }
        this.removeById(id);
    }

    @Override
    @CacheEvict(value = "category", allEntries = true)
    public CategoryDTO updateStatus(Long id, Integer status) {
        Category category = this.getById(id);
        if (category == null) {
            throw new IllegalArgumentException("品类不存在");
        }
        if (status == null || (status != 0 && status != 1)) {
            throw new IllegalArgumentException("状态不正确");
        }
        category.setStatus(status);
        this.updateById(category);
        return convertToDTO(category);
    }

    @Override
    @Cacheable(value = "category", key = "'tree:' + #categoryType", unless = "#result.isEmpty()")
    public List<CategoryDTO> getCategoryTree(Integer categoryType) {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1);
        if (categoryType != null) {
            wrapper.eq(Category::getCategoryType, categoryType);
        }
        wrapper.orderByAsc(Category::getSortOrder);
        
        List<Category> allCategories = this.list(wrapper);
        
        List<Category> rootCategories = allCategories.stream()
                .filter(c -> c.getParentId() == 0 || c.getParentId() == null)
                .collect(Collectors.toList());
        
        List<CategoryDTO> result = new ArrayList<>();
        for (Category root : rootCategories) {
            CategoryDTO dto = convertToDTO(root);
            dto.setChildren(getChildren(root.getId(), allCategories));
            result.add(dto);
        }
        
        return result;
    }

    @Override
    public List<CategoryDTO> getAllCategories() {
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1);
        wrapper.orderByAsc(Category::getSortOrder);
        
        List<Category> categories = this.list(wrapper);
        return categories.stream().map(this::convertToDTO).collect(Collectors.toList());
    }

    private List<CategoryDTO> getChildren(Long parentId, List<Category> allCategories) {
        return allCategories.stream()
                .filter(c -> parentId.equals(c.getParentId()))
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private CategoryDTO convertToDTO(Category category) {
        CategoryDTO dto = new CategoryDTO();
        BeanUtil.copyProperties(category, dto);
        dto.setCategoryTypeName(category.getCategoryTypeName());
        dto.setStatusName(category.getStatusName());
        return dto;
    }
}
