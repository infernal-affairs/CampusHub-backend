package com.wjd.controller;

import com.wjd.common.Result;
import com.wjd.dto.CategoryRequest;
import com.wjd.entity.ActivityCategory;
import com.wjd.service.CategoryService;
import com.wjd.utils.CurrentUserHolder;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public Result<ActivityCategory> create(@RequestBody @Valid CategoryRequest request) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return categoryService.create(request);
    }

    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Integer id, @RequestBody @Valid CategoryRequest request) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return categoryService.update(id, request);
    }

    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Integer id, @RequestParam Integer enabled) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return categoryService.updateStatus(id, enabled);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id) {
        List<String> roles = CurrentUserHolder.getRoles();
        if (roles == null || !roles.contains("ADMIN")) {
            return Result.error(403, "无权限访问");
        }
        return categoryService.delete(id);
    }
}
