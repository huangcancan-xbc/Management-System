package com.neusoft.education.groupbuy.controller;

import com.neusoft.education.groupbuy.entity.User;
import com.neusoft.education.groupbuy.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    // 游客登录（无需密码）
    @PostMapping("/guest-login")
    public ResponseEntity<?> guestLogin() {
        try {
            // 查找或创建游客用户
            Optional<User> guestUser = userRepository.findByUsername("guest");
            User user;
            
            if (guestUser.isPresent()) {
                user = guestUser.get();
                user.setLastLoginAt(LocalDateTime.now());
                userRepository.save(user);
            } else {
                // 创建游客用户
                user = new User();
                user.setUsername("guest");
                user.setPassword("guest123");
                user.setEmail("guest@neusoft.edu.cn");
                user.setRole(User.UserRole.USER);
                user.setStatus(User.UserStatus.ACTIVE);
                user.setLastLoginAt(LocalDateTime.now());
                user = userRepository.save(user);
            }

            return ResponseEntity.ok(Map.of(
                "success", true,
                "message", "游客登录成功",
                "user", Map.of(
                    "id", user.getId(),
                    "username", user.getUsername(),
                    "role", user.getRole(),
                    "email", user.getEmail(),
                    "lastLoginAt", user.getLastLoginAt()
                ),
                "token", "guest-token-" + System.currentTimeMillis() // 简单的令牌
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "游客登录失败: " + e.getMessage()
            ));
        }
    }

    // 管理员登录（简单验证）
    @PostMapping("/admin-login")
    public ResponseEntity<?> adminLogin(@RequestBody Map<String, String> loginData) {
        try {
            String username = loginData.get("username");
            String password = loginData.get("password");

            if (username == null || password == null) {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "用户名和密码不能为空"
                ));
            }

            // 简单的管理员验证（实际项目中应该使用加密密码）
            if ("root".equals(username) && "123456".equals(password)) {
                Optional<User> adminUser = userRepository.findByUsername("root");
                User user;
                
                if (adminUser.isPresent()) {
                    user = adminUser.get();
                    user.setLastLoginAt(LocalDateTime.now());
                    userRepository.save(user);
                } else {
                    // 创建管理员用户
                    user = new User();
                    user.setUsername("root");
                    user.setPassword("123456");
                    user.setEmail("root@neusoft.edu.cn");
                    user.setRole(User.UserRole.ADMIN);
                    user.setStatus(User.UserStatus.ACTIVE);
                    user.setLastLoginAt(LocalDateTime.now());
                    user = userRepository.save(user);
                }

                return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "管理员登录成功",
                    "user", Map.of(
                        "id", user.getId(),
                        "username", user.getUsername(),
                        "role", user.getRole(),
                        "email", user.getEmail(),
                        "lastLoginAt", user.getLastLoginAt()
                    ),
                    "token", "admin-token-" + System.currentTimeMillis()
                ));
            } else {
                return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "error", "用户名或密码错误"
                ));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "登录失败: " + e.getMessage()
            ));
        }
    }



    // 获取当前用户信息
    @GetMapping("/current-user")
    public ResponseEntity<?> getCurrentUser(@RequestParam String token) {
        try {
            // 简单的令牌验证
            if (token.startsWith("guest-token-")) {
                Optional<User> user = userRepository.findByUsername("guest");
                if (user.isPresent()) {
                    return ResponseEntity.ok(Map.of(
                        "user", Map.of(
                            "id", user.get().getId(),
                            "username", user.get().getUsername(),
                            "role", user.get().getRole(),
                            "email", user.get().getEmail()
                        )
                    ));
                }
            } else if (token.startsWith("admin-token-")) {
                Optional<User> user = userRepository.findByUsername("root");
                if (user.isPresent()) {
                    return ResponseEntity.ok(Map.of(
                        "user", Map.of(
                            "id", user.get().getId(),
                            "username", user.get().getUsername(),
                            "role", user.get().getRole(),
                            "email", user.get().getEmail()
                        )
                    ));
                }

            }

            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "无效的令牌"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "error", "获取用户信息失败: " + e.getMessage()
            ));
        }
    }

    // 登出
    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok(Map.of(
            "success", true,
            "message", "登出成功"
        ));
    }
}