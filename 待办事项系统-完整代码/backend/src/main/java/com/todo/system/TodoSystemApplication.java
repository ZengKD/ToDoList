package com.todo.system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.todo.system.mapper")
public class TodoSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(TodoSystemApplication.class, args);
    }
}
