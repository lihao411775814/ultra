package com.ultra.common.utils.bean;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.List;

/**
 * Jackson 封装工具类
 * 目标：提供类似 FastJson 的静态调用体验
 */
public class JsonUtils {

    private static final Logger log = LoggerFactory.getLogger(JsonUtils.class);

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    static {
        // 初始化配置
        // 1. 允许序列化空对象
        OBJECT_MAPPER.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
        // 2. 反序列化时，遇到未知属性不报错 (非常重要！)
        OBJECT_MAPPER.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        // 3. 支持 JDK 8 时间模块 (LocalDateTime)
        OBJECT_MAPPER.registerModule(new JavaTimeModule());
    }

    // 私有构造，禁止实例化
    private JsonUtils() {}

    /**
     * 获取原生 ObjectMapper (以备不时之需)
     */
    public static ObjectMapper getObjectMapper() {
        return OBJECT_MAPPER;
    }

    /**
     * 对象转 JSON 字符串
     * (对应 FastJson.toJSONString)
     */
    public static String toJsonString(Object object) {
        if (object == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            log.error("json序列化失败: {}", object, e);
            throw new RuntimeException("json序列化失败");
        }
    }

    /**
     * JSON 字符串转对象
     * (对应 FastJson.parseObject)
     */
    public static <T> T parseObject(String text, Class<T> clazz) {
        if (!StringUtils.hasText(text)) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(text, clazz);
        } catch (IOException e) {
            log.error("json反序列化失败: {} -> {}", text, clazz.getName(), e);
            throw new RuntimeException("json反序列化失败");
        }
    }

    /**
     * JSON 字符串转 List
     * (对应 FastJson.parseArray)
     */
    public static <T> List<T> parseList(String text, Class<T> clazz) {
        if (!StringUtils.hasText(text)) {
            return null;
        }
        try {
            // Jackson 转 List 稍微麻烦点，这里封装好了
            return OBJECT_MAPPER.readValue(text, OBJECT_MAPPER.getTypeFactory().constructCollectionType(List.class, clazz));
        } catch (IOException e) {
            log.error("json反序列化List失败: {}", text, e);
            throw new RuntimeException("json反序列化List失败");
        }
    }

    /**
     * 创建一个空的 JSON 对象 (替代 JSONObject)
     */
    public static ObjectNode createObjectNode() {
        return OBJECT_MAPPER.createObjectNode();
    }

    /**
     * Map 转 Bean (解决 Redis 取出来是 Map 的问题)
     */
    public static <T> T mapToBean(Object map, Class<T> clazz) {
        return OBJECT_MAPPER.convertValue(map, clazz);
    }
}
