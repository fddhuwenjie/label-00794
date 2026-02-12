package com.taxi.mapper;

import com.taxi.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统用户Mapper接口
 */
@Mapper
public interface SysUserMapper {

    /** 插入用户 */
    int insert(SysUser user);

    /** 更新用户 */
    int updateById(SysUser user);

    /** 根据ID查询 */
    SysUser selectById(@Param("id") Long id);

    /** 根据用户名查询 */
    SysUser selectByUsername(@Param("username") String username);

    /** 根据手机号查询 */
    SysUser selectByPhone(@Param("phone") String phone);

    /** 分页查询用户列表 */
    List<SysUser> selectPage(@Param("offset") int offset, @Param("limit") int limit,
                             @Param("username") String username, @Param("role") String role);

    /** 统计总数 */
    long countPage(@Param("username") String username, @Param("role") String role);
}
