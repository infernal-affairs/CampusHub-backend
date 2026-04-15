package com.wjd.service;

import com.wjd.common.Result;

import java.util.Map;

public interface OperationLogService {

    Result<Map<String, Object>> list(int pageNum, int pageSize);
}
