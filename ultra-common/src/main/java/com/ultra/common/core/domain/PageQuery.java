package com.ultra.common.core.domain;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.Data;
import org.springframework.util.StringUtils;

/**
 * 分页请求参数基类
 * 自动适配 TanStack Table 的 0-based 索引
 */
@Data
public class PageQuery {

    /**
     * 页码 (0 表示第一页)
     */
    private Integer pageIndex = 0;

    /**
     * 每页条数
     */
    private Integer pageSize = 10;

    /**
     * 排序字段
     */
    private String sortField;

    /**
     * 排序方式 (asc/desc)
     */
    private String sortOrder;

    /**
     * 转换为 MyBatis-Plus 的 Page 对象
     * 核心逻辑：pageIndex + 1
     */
    public <T> IPage<T> toMpPage() {
        // 1. 处理页码：前端 0 -> 后端 1
        int current = (pageIndex == null || pageIndex < 0) ? 1 : pageIndex + 1;
        int size = (pageSize == null || pageSize < 1) ? 10 : pageSize;

        Page<T> page = new Page<>(current, size);

        // 2. 处理排序 (简单的防注入检查)
        if (StringUtils.hasText(sortField)) {
            // 这里建议加一个校验逻辑，防止 SQL 注入，比如检查字段是否在允许列表中
            // 此处简化处理
            String cleanField = sortField.replaceAll("[^a-zA-Z0-9_]", "");
            if ("desc".equalsIgnoreCase(sortOrder)) {
                page.addOrder(OrderItem.desc(cleanField));
            } else {
                page.addOrder(OrderItem.asc(cleanField));
            }
        }
        return page;
    }
}