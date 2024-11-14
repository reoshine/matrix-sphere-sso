package com.roshine.adp.security.app;

import org.apache.dubbo.config.spring.context.annotation.DubboComponentScan;
import org.apache.dubbo.config.spring.context.annotation.EnableDubbo;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * @author roshine
 * @version 1.0.0
 * @date 2022-06-14 22:47
 * @description
 */
@EnableDubbo
@DubboComponentScan(basePackages = "com.roshine.adp")
@ComponentScan(basePackages = {"com.roshine.adp"})
@MapperScan(basePackages = "com.roshine.adp.security.**.mapper")
@SpringBootApplication
public class SecurityApplication {
    public static void main(String[] args) {
        SpringApplication.run(SecurityApplication.class, args);
    }
}
