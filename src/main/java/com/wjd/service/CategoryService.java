package com.wjd.service;

import com.wjd.common.Result;
import com.wjd.dto.CategoryRequest;
import com.wjd.entity.ActivityCategory;

import java.util.List;

public interface CategoryService {

    Result<List<ActivityCategory>> listEnabled();

    Result<List<ActivityCategory>> listAll();

    Result<ActivityCategory> create(CategoryRequest request);

    Result<Void> update(Integer id, CategoryRequest request);

    Result<Void> updateStatus(Integer id, Integer enabled);

    Result<Void> delete(Integer id);
}
