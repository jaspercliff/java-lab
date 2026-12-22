package com.jasper.service;

import com.jasper.pojo.entity.SysUser;

import java.util.List;

/**
 * @author jasper
 * @since 2026-12-21
 */
public interface ISysUserService {

    SysUser getById(Long id);

    List<SysUser> list();

    SysUser save(SysUser entity);

    void deleteById(Long id);
}

