package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.dto.CategoryRequest;
import com.wjd.entity.ActivityCategory;
import com.wjd.mapper.ActivityCategoryMapper;
import com.wjd.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private ActivityCategoryMapper categoryMapper;

    @Override
    public Result<List<ActivityCategory>> listEnabled() {
        return Result.success(categoryMapper.findAllEnabled());
    }

    @Override
    public Result<List<ActivityCategory>> listAll() {
        return Result.success(categoryMapper.findAll());
    }

    @Override
    public Result<ActivityCategory> create(CategoryRequest request) {
        if (categoryMapper.findByName(request.getName()) != null) {
            return Result.error("分类名称已存在");
        }
        ActivityCategory category = new ActivityCategory();
        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setIcon(request.getIcon());
        category.setColor(request.getColor());
        category.setSortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0);
        category.setEnabled(1);
        categoryMapper.insert(category);
        return Result.success(category);
    }

    @Override
    public Result<Void> update(Integer id, CategoryRequest request) {
        ActivityCategory existing = categoryMapper.findById(id);
        if (existing == null) {
            return Result.error("分类不存在");
        }
        ActivityCategory byName = categoryMapper.findByName(request.getName());
        if (byName != null && !byName.getId().equals(id)) {
            return Result.error("分类名称已存在");
        }
        existing.setName(request.getName());
        existing.setDescription(request.getDescription());
        existing.setIcon(request.getIcon());
        existing.setColor(request.getColor());
        if (request.getSortOrder() != null) {
            existing.setSortOrder(request.getSortOrder());
        }
        categoryMapper.update(existing);
        return Result.success();
    }

    @Override
    public Result<Void> updateStatus(Integer id, Integer enabled) {
        ActivityCategory existing = categoryMapper.findById(id);
        if (existing == null) {
            return Result.error("分类不存在");
        }
        if (enabled != 0 && enabled != 1) {
            return Result.error("无效的状态值");
        }
        categoryMapper.updateEnabled(id, enabled);
        return Result.success();
    }

    @Override
    public Result<Void> delete(Integer id) {
        ActivityCategory existing = categoryMapper.findById(id);
        if (existing == null) {
            return Result.error("分类不存在");
        }
        int count = categoryMapper.countActivitiesByCategoryId(id);
        if (count > 0) {
            return Result.error("该分类下有 " + count + " 个活动，无法删除，请先移除相关活动");
        }
        categoryMapper.deleteById(id);
        return Result.success();
    }
}
