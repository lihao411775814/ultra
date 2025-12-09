package com.ultra.framework.web.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ultra.common.core.domain.entity.SysUser;
import com.ultra.common.core.domain.model.LoginUser;
import com.ultra.system.mapper.SysMenuMapper;
import com.ultra.system.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Set;

/**
 * 用户验证处理
 *
 * @author lihao
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired private SysMenuMapper menuMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1. 用 MP 查询用户
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUserName, username));

        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }

        // 2. 查询权限 (你需要重写 MenuMapper 里的查询逻辑)
        Set<String> perms = menuMapper.selectPermsByUserId(user.getUserId());

        // 3. 返回 LoginUser
        return new LoginUser(user, perms);
    }
}
