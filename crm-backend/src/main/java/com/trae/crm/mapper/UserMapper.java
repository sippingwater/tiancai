package com.trae.crm.mapper;

import com.trae.crm.entity.User;
import com.trae.crm.vo.PermVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户注册持久化接口。
 * 仅包含注册所需方法，不提供用户管理 CRUD。
 */
public interface UserMapper {

    /**
     * 按标准化后的邮箱统计用户数量。
     */
    long countByEmail(@Param("email") String email);

    /**
     * 新增注册用户并回填主键。
     */
    int insert(User user);

    /**
     * 按标准化邮箱查询登录用户。
     */
    User selectByEmail(@Param("email") String email);

    /**
     * 查询用户拥有的全部角色主键。
     */
    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);

    /**
     * 根据角色集合查询并去重权限名称与地址。
     */
    List<PermVO> selectPermUrlsByRoleIds(@Param("roleIds") List<Long> roleIds);
}
