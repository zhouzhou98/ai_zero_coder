package com.zhou.app;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;



@MapperScan("com.zhou.app.mapper")
@EnableDiscoveryClient
@ComponentScan("com.zhou")
@SpringBootApplication
public class AiZeroCoderAppApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiZeroCoderAppApplication.class, args);
    }

}
