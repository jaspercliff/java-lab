package com.jasper.mapper;

import com.jasper.pojo.entity.SysUser;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author jasper
 * @since 2026-12-21
 */
@Mapper
public interface SysUserMapper {

    SysUser selectById(Long id);

    List<SysUser> selectAll();

    int insert(SysUser entity);

    int deleteById(Long id);

    int updateSelective(SysUser entity);

    int updateById(SysUser entity);
}

