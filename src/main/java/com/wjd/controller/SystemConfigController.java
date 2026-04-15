package com.wjd.controller;

import com.wjd.annotation.RequireRole;
import com.wjd.common.Result;
import com.wjd.entity.SystemConfig;
import com.wjd.service.SystemConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/system-config")
public class SystemConfigController {

    @Autowired
    private SystemConfigService systemConfigService;

    @GetMapping
    @RequireRole("ADMIN")
    public Result<List<SystemConfig>> list() {
        return systemConfigService.listAll();
    }

    @GetMapping("/{key}")
    @RequireRole("ADMIN")
    public Result<String> get(@PathVariable String key) {
        return systemConfigService.getValue(key);
    }

    @PutMapping
    @RequireRole("ADMIN")
    public Result<Void> upsert(@RequestBody Map<String, String> body) {
        return systemConfigService.upsert(body.get("key"), body.get("value"), body.get("description"));
    }

    @DeleteMapping("/{key}")
    @RequireRole("ADMIN")
    public Result<Void> delete(@PathVariable String key) {
        return systemConfigService.delete(key);
    }
}
