package com.jasper.repository.impl;

import com.jasper.mapper.SysUserMapper;
import com.jasper.pojo.entity.SysUser;
import com.jasper.repository.ISysUserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author jasper
 * @since 2026-12-21
 */
@Repository
@RequiredArgsConstructor
public class SysUserRepositoryImpl implements ISysUserRepository {

    private final SysUserMapper mapper;

    @Override
    public SysUser getById(Long id) {
        return mapper.selectById(id);
    }

    @Override
    public List<SysUser> list() {
        return mapper.selectAll();
    }

    @Override
    public SysUser save(SysUser entity) {
        mapper.insert(entity);
        return entity;
    }

    @Override
    public void removeById(Long id) {
        mapper.deleteById(id);
    }
}

