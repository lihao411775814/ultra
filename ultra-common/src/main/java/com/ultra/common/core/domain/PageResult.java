package com.ultra.common.core.domain;

import com.baomidou.mybatisplus.core.metadata.IPage;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 分页响应数据载荷
 * @param items      数据列表
 * @param total      总条数
 * @param pageIndex  当前页码 (0-based)
 * @param pageSize   每页大小
 * @param pageCount  总页数
 */
public record PageResult<T>(
        List<T> items,
        long total,
        long pageIndex,
        long pageSize,
        long pageCount
) implements Serializable {

    /**
     * 将 MyBatis-Plus 的 IPage 转换为标准 PageResult
     */
    public static <T> PageResult<T> of(IPage<T> mpPage) {
        if (mpPage == null) {
            return empty();
        }
        // 转换逻辑：后端 1 -> 前端 0
        long currentPageZeroBased = mpPage.getCurrent() > 0 ? mpPage.getCurrent() - 1 : 0;

        return new PageResult<>(
                mpPage.getRecords(),
                mpPage.getTotal(),
                currentPageZeroBased,
                mpPage.getSize(),
                mpPage.getPages()
        );
    }

    /**
     * 空对象工厂
     */
    public static <T> PageResult<T> empty() {
        return new PageResult<>(Collections.emptyList(), 0, 0, 10, 0);
    }
}