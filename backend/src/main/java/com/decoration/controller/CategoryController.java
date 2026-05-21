package com.decoration.controller;

import com.decoration.common.Result;
import com.decoration.dto.CategoryDTO;
import com.decoration.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/list")
    public Result<List<CategoryDTO>> getCategoryList(@RequestParam(required = false) String categoryType) {
        Integer type = null;
        if (categoryType != null && !categoryType.isEmpty() && !"null".equals(categoryType) && !"undefined".equals(categoryType)) {
            try { type = Integer.parseInt(categoryType); } catch (Exception e) {}
        }
        List<CategoryDTO> list = categoryService.getCategoryList(type);
        return Result.success(list);
    }

    @GetMapping("/admin/list")
    public Result<List<CategoryDTO>> getAdminCategoryList(@RequestParam(required = false) String categoryType,
                                                          @RequestParam(required = false) String keyword) {
        Integer type = null;
        if (categoryType != null && !categoryType.isEmpty() && !"null".equals(categoryType) && !"undefined".equals(categoryType)) {
            try { type = Integer.parseInt(categoryType); } catch (Exception e) {}
        }
        List<CategoryDTO> list = categoryService.getAdminCategoryList(type, keyword);
        return Result.success(list);
    }

    @GetMapping("/tree")
    public Result<List<CategoryDTO>> getCategoryTree(@RequestParam(required = false) String categoryType) {
        Integer type = null;
        if (categoryType != null && !categoryType.isEmpty() && !"null".equals(categoryType) && !"undefined".equals(categoryType)) {
            try { type = Integer.parseInt(categoryType); } catch (Exception e) {}
        }
        List<CategoryDTO> tree = categoryService.getCategoryTree(type);
        return Result.success(tree);
    }

    @GetMapping("/{id}")
    public Result<CategoryDTO> getCategoryById(@PathVariable Long id) {
        CategoryDTO category = categoryService.getCategoryById(id);
        return Result.success(category);
    }

    @PostMapping
    public Result<CategoryDTO> addCategory(@RequestBody CategoryDTO categoryDTO) {
        CategoryDTO result = categoryService.addCategory(categoryDTO);
        return Result.success(result);
    }

    @PutMapping("/{id}")
    public Result<CategoryDTO> updateCategory(@PathVariable Long id, @RequestBody CategoryDTO categoryDTO) {
        CategoryDTO result = categoryService.updateCategory(id, categoryDTO);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success();
    }

    @PutMapping("/{id}/status")
    public Result<CategoryDTO> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> params) {
        CategoryDTO result = categoryService.updateStatus(id, params.get("status"));
        return Result.success(result);
    }
}
