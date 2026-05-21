package com.decoration.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.decoration.dto.CategoryDTO;
import com.decoration.entity.Category;
import java.util.List;

public interface CategoryService extends IService<Category> {
    List<CategoryDTO> getCategoryList(Integer categoryType);
    List<CategoryDTO> getAdminCategoryList(Integer categoryType, String keyword);
    CategoryDTO getCategoryById(Long id);
    CategoryDTO addCategory(CategoryDTO categoryDTO);
    CategoryDTO updateCategory(Long id, CategoryDTO categoryDTO);
    void deleteCategory(Long id);
    CategoryDTO updateStatus(Long id, Integer status);
    List<CategoryDTO> getCategoryTree(Integer categoryType);
    List<CategoryDTO> getAllCategories();
}
