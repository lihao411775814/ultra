package com.ultra;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 启动程序
 * @author lihao
 */
@SpringBootApplication()
public class UltraApplication {

    public static void main(String[] args) {
        SpringApplication.run(UltraApplication.class, args);
    }

}
