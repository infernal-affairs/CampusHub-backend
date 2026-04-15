package com.wjd.service.impl;

import com.wjd.common.Result;
import com.wjd.entity.OperationLog;
import com.wjd.mapper.OperationLogMapper;
import com.wjd.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OperationLogServiceImpl implements OperationLogService {

    @Autowired
    private OperationLogMapper operationLogMapper;

    @Override
    public Result<Map<String, Object>> list(int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<OperationLog> logs = operationLogMapper.findAll(offset, pageSize);
        long total = operationLogMapper.countAll();
        Map<String, Object> data = new HashMap<>();
        data.put("list", logs);
        data.put("total", total);
        data.put("pageNum", pageNum);
        data.put("pageSize", pageSize);
        return Result.success(data);
    }
}
