package com.todolist.api.config;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan("com.todolist.api.repository")
public class MyBatisConfig {
    // MyBatis 配置可以通过XML文件进行更详细的配置
}