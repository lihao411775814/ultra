package com.ultra.system.domain.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户Vo
 */
@Data
public class UserVo {
    // ID
    private Long userId;
    
    // 账号 (admin)
    private String userName;
    
    // 昵称 (管理员) - 用于右上角显示
    private String nickName;
    
    // 头像地址
    private String avatar;
    
    // 部门名称 (可选，看你需要不需要显示)
    private String deptName;
    
    // 手机号 (可选)
    private String phonenumber;
    
    // 性别 (可选)
    private String sex;

    // 创建时间 (可选)
    private LocalDateTime createTime;
}