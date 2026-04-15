package com.wjd.controller;

import com.wjd.annotation.RequireRole;
import com.wjd.common.Result;
import com.wjd.dto.CategoryRequest;
import com.wjd.entity.ActivityCategory;
import com.wjd.service.CategoryService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类管理 - 查询对所有用户开放，增删改仅管理员
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping
    public Result<List<ActivityCategory>> list() {
        return categoryService.listAll();
    }

    @PostMapping
    @RequireRole("ADMIN")
    public Result<ActivityCategory> create(@RequestBody @Valid CategoryRequest request) {
        return categoryService.create(request);
    }

    @PutMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> update(@PathVariable Integer id, @RequestBody @Valid CategoryRequest request) {
        return categoryService.update(id, request);
    }

    @PutMapping("/{id}/status")
    @RequireRole("ADMIN")
    public Result<Void> updateStatus(@PathVariable Integer id, @RequestParam Integer enabled) {
        return categoryService.updateStatus(id, enabled);
    }

    @DeleteMapping("/{id}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable Integer id) {
        return categoryService.delete(id);
    }
}
