//package com.roshine.adp.security.app.config;
//
//import com.github.xiaoymin.knife4j.spring.annotations.EnableKnife4j;
//import io.swagger.annotations.Api;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import springfox.documentation.builders.ApiInfoBuilder;
//import springfox.documentation.builders.PathSelectors;
//import springfox.documentation.builders.RequestHandlerSelectors;
//import springfox.documentation.service.ApiInfo;
//import springfox.documentation.service.Contact;
//import springfox.documentation.spi.DocumentationType;
//import springfox.documentation.spring.web.plugins.Docket;
//
///**
// * @author roshine
// * @version 1.0.0
// * @date 2023-09-08 20:47
// */
//@Slf4j
//@Configuration
//@EnableKnife4j
//public class Knife4jConfig {
//
//    @Value("${spring.application.name}")
//    private String applicationName;
//    @Bean
//    public Docket defaultApi() {
//        return new Docket(DocumentationType.SWAGGER_2)
//                .apiInfo(apiInfo())
//                .groupName(applicationName)
//                .select()
//                // 添加@Api注解才显示
//                .apis(RequestHandlerSelectors.withClassAnnotation(Api.class))
//                .paths(PathSelectors.any())
//                .build();
//    }
//
//    /**
//     * swagger-api接口描述信息
//     */
//    private ApiInfo apiInfo() {
//        return new ApiInfoBuilder()
//                .title("API文档")
//                .description("API文档")
//                .contact(new Contact("roshine", "http://localhost:7001/adp-sso/doc.html", "reoshine@163.com"))
//                .version("1.0.0")
//                .build();
//    }
//}
