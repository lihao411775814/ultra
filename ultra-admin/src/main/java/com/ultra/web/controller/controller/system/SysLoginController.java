package com.ultra.web.controller.controller.system;

import com.ultra.common.core.controller.BaseController;
import com.ultra.common.core.domain.R;
import com.ultra.common.core.domain.entity.SysUser;
import com.ultra.common.core.domain.model.LoginBody;
import com.ultra.common.core.domain.model.LoginUser;
import com.ultra.common.utils.SecurityUtils;
import com.ultra.framework.web.service.SysLoginService;
import com.ultra.framework.web.service.SysPermissionService;
import com.ultra.system.convert.SysUserConvert;
import com.ultra.system.domain.vo.UserInfoVo;
import com.ultra.system.domain.vo.UserVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

/**
 * 登录验证
 * 
 * @author lihao
 */
@RestController
public class SysLoginController extends BaseController {
    @Autowired
    private SysLoginService loginService;

    @Autowired
    private SysPermissionService permissionService;

    @Autowired
    private SysUserConvert userConvert;

    /**
     * 登录方法
     * 
     * @param loginBody 登录信息
     * @return 结果
     */
    @PostMapping("/login")
    public R<String> login(@RequestBody LoginBody loginBody) {
        // 1. 登录鉴权 (调用 Spring Security)
        String token = loginService.login(loginBody.getUsername(), loginBody.getPassword());

        // 2. 直接返回 Token 字符串
        return R.ok(token);
    }

    @GetMapping("/getInfo")
    public R<UserInfoVo> getInfo() {
        LoginUser loginUser = SecurityUtils.getLoginUser();
        SysUser user = loginUser.getUser();

        // 组装角色和权限集合
        Set<String> roles = permissionService.getRolePermission(user);
        Set<String> permissions = permissionService.getMenuPermission(user);

        UserVo userVo = userConvert.toVo(user);

        UserInfoVo vo = new UserInfoVo();
        vo.setUser(userVo);
        vo.setRoles(roles);
        vo.setPermissions(permissions);

        return R.ok(vo);
    }
}
