package com.neusoft.education.groupbuy.config;

import com.neusoft.education.groupbuy.entity.GroupBuyItem;
import com.neusoft.education.groupbuy.entity.Student;
import com.neusoft.education.groupbuy.entity.User;
import com.neusoft.education.groupbuy.repository.GroupBuyItemRepository;
import com.neusoft.education.groupbuy.repository.StudentRepository;
import com.neusoft.education.groupbuy.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;

@Component  // 启用数据初始化器，创建测试数据
public class StudentDataInitializer implements CommandLineRunner {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GroupBuyItemRepository groupBuyItemRepository;

    @Override
    public void run(String... args) throws Exception {
        // 只在数据库为空时初始化数据，避免重复初始化
        if (studentRepository.count() == 0) {
            initializeStudentData();
        }

        if (userRepository.count() == 0) {
            initializeUserData();
        }

        if (groupBuyItemRepository.count() == 0) {
            initializeGroupBuyData();
        }
    }

    private void initializeStudentData() {
        // 创建示例学生数据（只创建3条）
        Student[] students = {
            new Student("20252025", "张三", Student.Gender.MALE, "计科", "计科9班"),
            new Student("2025666", "李四", Student.Gender.FEMALE, "软件工程", "软工1班"),
            new Student("2025888", "王五", Student.Gender.MALE, "网络工程", "网工100班")
        };

        // 为学生添加详细信息
        for (int i = 0; i < students.length; i++) {
            Student student = students[i];
            
            // 设置年级
            student.setGrade(1); // 都是2024级新生，为1年级
            
            // 设置出生日期（随机生成2005-2006年的日期）
            LocalDate birthDate = LocalDate.of(2005 + (i % 2), (i % 12) + 1, (i % 28) + 1);
            student.setBirthDate(birthDate);
            
            // 设置邮箱
            student.setEmail(student.getStudentNumber() + "@student.neusoft.edu.cn");
            
            // 设置手机号（模拟数据）
            student.setPhone("1" + (38 + i % 5) + String.format("%08d", 10000000 + i));
            
            // 设置地址（使用中文地址）
            String[] addresses = {
                "西安明德", "清华", "北大"
            };
            student.setAddress(addresses[i % addresses.length]);
            
            // 设置头像URL（使用默认头像）
            student.setAvatarUrl("/images/avatars/default_" + (student.getGender() == Student.Gender.MALE ? "male" : "female") + ".svg");
            
            // 设置备注（使用中文）
            if (i % 3 == 0) {
                student.setRemarks("优秀学生，积极参与课外活动");
            } else if (i % 3 == 1) {
                student.setRemarks("性格开朗，团队合作能力强");
            } else {
                student.setRemarks("具有创新精神，善于思考问题");
            }
            
            // 大部分学生状态为在读，少数设置为其他状态做演示
            if (i == students.length - 1) {
                student.setStatus(Student.StudentStatus.SUSPENDED); // 最后一个学生设为休学
                student.setRemarks("因个人原因暂时休学");
            } else {
                student.setStatus(Student.StudentStatus.ACTIVE);
            }
        }

        // 保存所有学生数据
        studentRepository.saveAll(Arrays.asList(students));
        
        System.out.println("=== 学生数据初始化完成 ===");
        System.out.println("已创建 " + students.length + " 名学生的示例数据");
        System.out.println("涵盖专业：计算机科学与技术、软件工程、网络工程、数据科学与大数据技术、人工智能");
    }

    private void initializeUserData() {
        // 创建系统管理员用户
        User admin = new User();
        admin.setUsername("root");
        admin.setPassword("123456"); // 添加密码
        admin.setEmail("root@neusoft.edu.cn");
        admin.setRole(User.UserRole.ADMIN);
        admin.setStatus(User.UserStatus.ACTIVE);

        // 创建游客用户
        User guest = new User();
        guest.setUsername("guest");
        guest.setPassword("guest123"); // 添加密码
        guest.setEmail("guest@neusoft.edu.cn");
        guest.setRole(User.UserRole.USER);
        guest.setStatus(User.UserStatus.ACTIVE);

        userRepository.saveAll(Arrays.asList(admin, guest));
        
        System.out.println("=== 用户数据初始化完成 ===");
        System.out.println("已创建管理员(root/123456)、游客用户账号");
    }

    private void initializeGroupBuyData() {
        // 创建示例团购商品数据（只创建3条）
        GroupBuyItem[] items = {
            new GroupBuyItem("Wireless Bluetooth Headphones", "High-quality wireless headphones with noise cancellation", 
                           new BigDecimal("299.00"), new BigDecimal("199.00"), 10, 50, GroupBuyItem.Category.ELECTRONICS),
            
            new GroupBuyItem("Programming Book Set", "Complete set of programming books for computer science students", 
                           new BigDecimal("500.00"), new BigDecimal("350.00"), 15, 30, GroupBuyItem.Category.BOOKS),
            
            new GroupBuyItem("University T-Shirt", "Official university branded t-shirt in various sizes", 
                           new BigDecimal("89.00"), new BigDecimal("59.00"), 20, 100, GroupBuyItem.Category.CLOTHING)
        };

        // 为商品添加详细信息
        for (int i = 0; i < items.length; i++) {
            GroupBuyItem item = items[i];
            
            // 设置现在参与人数（模拟数据）
            item.setCurrentQuantity(i + 3); // 3-10人已参与
            
            // 设置状态（大部分为进行中）
            if (i == items.length - 1) {
                item.setStatus(GroupBuyItem.Status.PAUSED); // 最后一个设为暂停
            } else {
                item.setStatus(GroupBuyItem.Status.ACTIVE);
            }
        }

        // 保存所有团购商品数据
        groupBuyItemRepository.saveAll(Arrays.asList(items));
        
        System.out.println("=== 团购数据初始化完成 ===");
        System.out.println("已创建 " + items.length + " 个团购商品的示例数据");
        System.out.println("涵盖分类：电子产品、图书文具、服装配饰");
    }
}