package com.zq.nautical;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.zq.nautical.mapper")
public class NauticalApplication {

    public static void main(String[] args) {
        SpringApplication.run(NauticalApplication.class, args);
    }
}
