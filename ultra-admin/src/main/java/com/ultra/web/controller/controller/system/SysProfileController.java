package com.ultra.web.controller.controller.system;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.ultra.common.annotation.Log;
import com.ultra.common.config.UltraConfig;
import com.ultra.common.core.controller.BaseController;
import com.ultra.common.core.domain.R;
import com.ultra.common.core.domain.entity.SysUser;
import com.ultra.common.core.domain.model.LoginUser;
import com.ultra.common.enums.BusinessType;
import com.ultra.common.utils.DateUtils;
import com.ultra.common.utils.SecurityUtils;
import com.ultra.common.utils.StringUtils;
import com.ultra.common.utils.bean.JsonUtils;
import com.ultra.common.utils.file.FileUploadUtils;
import com.ultra.common.utils.file.FileUtils;
import com.ultra.common.utils.file.MimeTypeUtils;
import com.ultra.framework.web.service.TokenService;
import com.ultra.system.domain.vo.UserProfileVo;
import com.ultra.system.service.ISysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * 个人信息 业务处理
 *
 * @author lihao
 */
@RestController
@RequestMapping("/system/user/profile")
public class SysProfileController extends BaseController
{
    @Autowired
    private ISysUserService userService;

    @Autowired
    private TokenService tokenService;

    /**
     * 个人信息
     */
    @GetMapping("/profile")
// 1. 返回值明确为 R<UserProfileVo>
    public R<UserProfileVo> profile()
    {
        LoginUser loginUser = getLoginUser();
        SysUser user = loginUser.getUser();

        // 2. 获取额外信息
        String roleGroup = userService.selectUserRoleGroup(loginUser.getUsername());
        String postGroup = userService.selectUserPostGroup(loginUser.getUsername());

        // 3. 组装 VO 并返回
        UserProfileVo vo = new UserProfileVo(user, roleGroup, postGroup);

        return R.ok(vo);
    }

    /**
     * 修改用户
     */
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PutMapping
    public R<Void> updateProfile(@RequestBody SysUser user)
    {
        LoginUser loginUser = getLoginUser();
        SysUser currentUser = loginUser.getUser();
        currentUser.setNickName(user.getNickName());
        currentUser.setEmail(user.getEmail());
        currentUser.setPhonenumber(user.getPhonenumber());
        currentUser.setSex(user.getSex());
        if (StringUtils.isNotEmpty(user.getPhonenumber()) && !userService.checkPhoneUnique(currentUser))
        {
            return error("修改用户'" + loginUser.getUsername() + "'失败，手机号码已存在");
        }
        if (StringUtils.isNotEmpty(user.getEmail()) && !userService.checkEmailUnique(currentUser))
        {
            return error("修改用户'" + loginUser.getUsername() + "'失败，邮箱账号已存在");
        }
        if (userService.updateUserProfile(currentUser) > 0)
        {
            // 更新缓存用户信息
            tokenService.setLoginUser(loginUser);
            return success();
        }
        return error("修改个人信息异常，请联系管理员");
    }

    /**
     * 重置密码
     */
    @Log(title = "个人信息", businessType = BusinessType.UPDATE)
    @PutMapping("/updatePwd")
    public R<Void> updatePwd(@RequestBody Map<String, String> params)
    {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        LoginUser loginUser = getLoginUser();
        Long userId = loginUser.getUserId();
        String password = loginUser.getPassword();
        if (!SecurityUtils.matchesPassword(oldPassword, password))
        {
            return error("修改密码失败，旧密码错误");
        }
        if (SecurityUtils.matchesPassword(newPassword, password))
        {
            return error("新密码不能与旧密码相同");
        }
        newPassword = SecurityUtils.encryptPassword(newPassword);
        if (userService.resetUserPwd(userId, newPassword) > 0)
        {
            // 更新缓存用户密码&密码最后更新时间
            // loginUser.getUser().setPwdUpdateDate(DateUtils.getNowDate());
            loginUser.getUser().setPassword(newPassword);
            tokenService.setLoginUser(loginUser);
            return success();
        }
        return error("修改密码异常，请联系管理员");
    }

    /**
     * 头像上传
     */
    @Log(title = "用户头像", businessType = BusinessType.UPDATE)
    @PostMapping("/avatar")
    public R<Void> avatar(@RequestParam("avatarfile") MultipartFile file) throws Exception
    {
        if (!file.isEmpty())
        {
            LoginUser loginUser = getLoginUser();
            String avatar = FileUploadUtils.upload(UltraConfig.getAvatarPath(), file, MimeTypeUtils.IMAGE_EXTENSION, true);
            if (userService.updateUserAvatar(loginUser.getUserId(), avatar))
            {
                String oldAvatar = loginUser.getUser().getAvatar();
                if (StringUtils.isNotEmpty(oldAvatar))
                {
                    FileUtils.deleteFile(UltraConfig.getProfile() + FileUtils.stripPrefix(oldAvatar));
                }
                // 更新缓存用户头像
                loginUser.getUser().setAvatar(avatar);
                tokenService.setLoginUser(loginUser);
                return R.ok();
            }
        }
        return error("上传图片异常，请联系管理员");
    }
}
