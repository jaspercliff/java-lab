package com.jasper.controller;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jasper.pojo.entity.SysUser;
import com.jasper.result.ApiResult;
import com.jasper.service.ISysUserService;

import lombok.RequiredArgsConstructor;

/**
 * @author jasper
 * @since 2026-12-21
 */
@RestController
@RequestMapping("/sysUsers")
@RequiredArgsConstructor
public class SysUserController {

    private final ISysUserService service;

    @GetMapping("/{id}")
    public ApiResult<SysUser> getById(@PathVariable("id") Long id) {
        return ApiResult.success(service.getById(id));
    }

    @GetMapping
    public ApiResult<List<SysUser>> list() {
        return ApiResult.success(service.list());
    }

    @PostMapping
    public ApiResult<SysUser> save(@RequestBody SysUser entity) {
        return ApiResult.success(service.save(entity));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable("id") Long id) {
        service.deleteById(id);
        return ApiResult.success();
    }
}
