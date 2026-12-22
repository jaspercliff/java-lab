package com.jasper.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jasper.pojo.entity.SysUser;
import com.jasper.repository.ISysUserRepository;
import com.jasper.service.ISysUserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * @author jasper
 * @since 2026-12-21
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class SysUserServiceImpl implements ISysUserService {

    private final ISysUserRepository repository;

    /**
     * 有事务（@Transactional）：复用同一个 SqlSession → 一级缓存生效。<br>
     * 无事务：每次 Mapper 调用新建并关闭 SqlSession → 一级缓存不生效。
     */
    @Override
    public SysUser getById(Long id) {
        SysUser first = repository.getById(id);
        SysUser second = repository.getById(id);
        log.info("same instance: {}", first == second);
        return repository.getById(id);
    }

    @Override
    public List<SysUser> list() {
        return repository.list();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysUser save(SysUser entity) {
        repository.save(entity);
        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteById(Long id) {
        repository.removeById(id);
    }
}
