package com.ultra.framework.config;

import com.ultra.common.filter.RepeatableFilter;
import jakarta.servlet.DispatcherType;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Filter配置
 *
 * @author lihao
 */
@Configuration
public class FilterConfig
{
    @Bean
    public FilterRegistrationBean<RepeatableFilter> repeatableFilterRegistration()
    {
        FilterRegistrationBean<RepeatableFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new RepeatableFilter());
        registration.addUrlPatterns("/*");
        registration.setName("repeatableFilter");
        registration.setOrder(FilterRegistrationBean.LOWEST_PRECEDENCE);
        // 设置分发类型
        registration.setDispatcherTypes(DispatcherType.REQUEST);
        return registration;
    }
}