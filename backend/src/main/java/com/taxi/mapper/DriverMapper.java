package com.taxi.mapper;

import com.taxi.entity.Driver;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 司机Mapper接口
 */
@Mapper
public interface DriverMapper {

    /** 插入司机 */
    int insert(Driver driver);

    /** 更新司机 */
    int updateById(Driver driver);

    /** 根据ID查询 */
    Driver selectById(@Param("id") Long id);

    /** 根据用户ID查询 */
    Driver selectByUserId(@Param("userId") Long userId);

    /** 根据手机号查询 */
    Driver selectByPhone(@Param("phone") String phone);

    /** 分页查询司机列表 */
    List<Driver> selectPage(@Param("offset") int offset, @Param("limit") int limit,
                            @Param("name") String name, @Param("phone") String phone,
                            @Param("auditStatus") String auditStatus, @Param("workStatus") String workStatus);

    /** 统计总数 */
    long countPage(@Param("name") String name, @Param("phone") String phone,
                   @Param("auditStatus") String auditStatus, @Param("workStatus") String workStatus);

    /** 根据审核状态和工作状态查询 */
    List<Driver> selectByAuditStatusAndWorkStatusIn(@Param("auditStatus") String auditStatus,
                                                     @Param("workStatusList") List<String> workStatusList);

    /** 统计总司机数 */
    long countTotal();

    /** 统计在线司机数 */
    long countOnline();

    /** 统计待审核司机数 */
    long countPending();
}
