package com.zhou.user;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

@MapperScan("com.zhou.user.mapper")
@ComponentScan("com.zhou")
@EnableDiscoveryClient
@SpringBootApplication
public class AiZeroCoderUserApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiZeroCoderUserApplication.class, args);
    }

}
