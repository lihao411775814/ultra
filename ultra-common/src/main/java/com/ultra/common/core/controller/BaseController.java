package com.ultra.common.core.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ultra.common.core.domain.PageResult;
import com.ultra.common.core.domain.R;
import com.ultra.common.core.domain.model.LoginUser;
import com.ultra.common.utils.SecurityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BaseController {

    protected final Logger logger = LoggerFactory.getLogger(this.getClass());

    /**
     * 🟢 核心方法：响应请求分页数据
     * 必须接收 MP 的 IPage，返回 R<PageResult>
     */
    protected <T> R<PageResult<T>> getDataTable(IPage<T> page) {
        // 直接调用 PageResult 的静态工厂方法
        // 它会自动把 IPage 转换成前端需要的 {rows, total, pageIndex...}
        return R.ok(PageResult.of(page));
    }

    /**
     * 响应返回结果 (int版)
     */
    protected R<Void> toAjax(int rows) {
        return rows > 0 ? R.ok() : R.fail("操作失败");
    }

    /**
     * 响应返回结果 (boolean版)
     */
    protected R<Void> toAjax(boolean result) {
        return result ? R.ok() : R.fail("操作失败");
    }

    public LoginUser getLoginUser() {
        return SecurityUtils.getLoginUser();
    }

    public Long getUserId() {
        return getLoginUser().getUserId();
    }

    public String getUsername() {
        return getLoginUser().getUsername();
    }

    protected R<Void> success() {
        return R.ok();
    }

    protected <T> R<T> success(T data) {
        return R.ok(data);
    }

    protected R<Void> error() {
        return R.fail("操作失败");
    }

    protected R<Void> error(String message) {
        return R.fail(message);
    }

    protected R<Void> error(int code, String message) {
        return R.fail(code, message);
    }
}
