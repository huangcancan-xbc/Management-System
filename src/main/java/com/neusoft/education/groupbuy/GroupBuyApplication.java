package com.neusoft.education.groupbuy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GroupBuyApplication {
    public static void main(String[] args) {
        SpringApplication.run(GroupBuyApplication.class, args);
        System.out.println("\n\n========================================");
        System.out.println("🎉 学生管理系统启动成功！");
        System.out.println("🌍 访问地址: http://localhost:8080");
        System.out.println("========================================\n\n");
    }
}