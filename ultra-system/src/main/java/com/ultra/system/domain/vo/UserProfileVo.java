package com.ultra.system.domain.vo;

import com.ultra.common.core.domain.entity.SysUser;
import lombok.Data;

/**
 * 用户个人中心信息 VO
 */
@Data
public class UserProfileVo {

    // 用户基本信息
    // 如果你已经有了 SysUserVo，这里建议换成 SysUserVo 以隐藏密码字段
    // 如果暂时不想动，先用 SysUser
    private SysUser user;

    // 角色组名 (例如: "管理员, 普通用户")
    private String roleGroup;

    // 岗位组名 (例如: "董事长, 项目经理")
    private String postGroup;

    // 构造方法方便使用
    public UserProfileVo(SysUser user, String roleGroup, String postGroup) {
        this.user = user;
        this.roleGroup = roleGroup;
        this.postGroup = postGroup;
    }
}