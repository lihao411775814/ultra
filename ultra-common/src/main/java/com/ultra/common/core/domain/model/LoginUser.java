package com.ultra.common.core.domain.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ultra.common.core.domain.entity.SysUser;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 登录用户身份权限
 * 实现 Spring Security 的标准接口
 */
@Data
@NoArgsConstructor
public class LoginUser implements UserDetails {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String token;
    private Long loginTime;
    private Long expireTime;
    private String ipaddr;
    private String loginLocation;
    private String browser;
    private String os;

    /**
     * 权限列表
     */
    private Set<String> permissions;

    /**
     * 用户信息
     */
    private SysUser user;

    public LoginUser(SysUser user, Set<String> permissions) {
        this.user = user;
        this.userId = user.getUserId();
        this.permissions = permissions;
    }

    // --- 下面是 Spring Security 必须的方法 ---

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // 防止序列化到 Redis 时带上这个，没必要
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (permissions == null) {
            return null;
        }
        // 把字符串权限 "system:user:list" 变成 Security 的 Authority 对象
        return permissions.stream()
                .map(SimpleGrantedAuthority::new)
                .collect(Collectors.toSet());
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUserName();
    }

    /** 账户是否未过期 */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /** 账户是否未锁定 */
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /** 密码是否未过期 */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /** 账户是否可用 (对应 status 字段) */
    @Override
    public boolean isEnabled() {
        return "0".equals(user.getStatus());
    }
}