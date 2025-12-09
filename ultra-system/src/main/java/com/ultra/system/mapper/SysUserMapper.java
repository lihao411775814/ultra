package com.ultra.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ultra.common.core.domain.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    /**
     * 根据条件分页查询用户列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    List<SysUser> selectUserList(@Param("user") SysUser user);

    /**
     * 通过用户名查询用户 (保留若依的 XML 逻辑，或者用 MP Wrapper 替代)
     * 建议：暂时保留 XML，因为原来的 SQL 关联了 dept 和 role，写 Wrapper 比较麻烦
     */
    SysUser selectUserByUserName(@Param("userName") String userName);

    /**
     * 通过手机号查询用户
     */
    SysUser selectUserByPhonenumber(@Param("phonenumber") String phonenumber);

    /**
     * 通过邮箱查询用户
     */
    SysUser selectUserByEmail(@Param("email") String email);

    /**
     * 根据条件分页查询已分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    List<SysUser> selectAllocatedList(@Param("user") SysUser user);

    /**
     * 根据条件分页查询已分配用户角色列表（支持 MyBatis-Plus 分页）
     *
     * @param page 分页对象
     * @param user 用户信息
     * @return 分页结果
     */
    IPage<SysUser> selectAllocatedList(IPage<SysUser> page, @Param("user") SysUser user);

    /**
     * 根据条件分页查询未分配用户角色列表
     *
     * @param user 用户信息
     * @return 用户信息集合信息
     */
    List<SysUser> selectUnallocatedList(@Param("user") SysUser user);

    /**
     * 根据条件分页查询未分配用户角色列表（支持 MyBatis-Plus 分页）
     *
     * @param page 分页对象
     * @param user 用户信息
     * @return 分页结果
     */
    IPage<SysUser> selectUnallocatedList(IPage<SysUser> page, @Param("user") SysUser user);

    /**
     * 校验用户名称是否唯一
     *
     * @param userName 用户名称
     * @return 用户信息
     */
    SysUser checkUserNameUnique(@Param("userName") String userName);

    /**
     * 校验手机号码是否唯一
     *
     * @param phonenumber 手机号码
     * @return 用户信息
     */
    SysUser checkPhoneUnique(@Param("phonenumber") String phonenumber);

    /**
     * 校验email是否唯一
     *
     * @param email 邮箱
     * @return 用户信息
     */
    SysUser checkEmailUnique(@Param("email") String email);

    /**
     * 新增用户信息
     *
     * @param user 用户信息
     * @return 结果
     */
    int insertUser(@Param("user") SysUser user);
}
