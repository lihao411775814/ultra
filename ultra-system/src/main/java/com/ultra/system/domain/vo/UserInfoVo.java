package com.ultra.system.domain.vo;

import lombok.Data;

import java.util.Set;

/**
 * 登录VO
 *
 * @author lihao
 */
@Data
public class UserInfoVo {

    private UserVo user;

    private Set<String> roles;

    private Set<String> permissions;
}
