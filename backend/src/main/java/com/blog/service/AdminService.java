package com.blog.service;

import com.blog.common.JwtUtil;
import com.blog.dto.LoginDTO;
import com.blog.entity.Admin;
import com.blog.mapper.AdminMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AdminService {

    @Autowired
    private AdminMapper adminMapper;

    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    /**
     * 启动时检查admin密码是否有效，无效则自动重置为默认密码
     */
    @PostConstruct
    public void initPassword() {
        try {
            Admin admin = adminMapper.findByUsername("admin");
            if (admin == null) return;
            // 尝试验证默认密码，如果失败则说明密码哈希无效，需要重置
            try {
                if (!encoder.matches("admin123", admin.getPassword())) {
                    String encoded = encoder.encode("admin123");
                    adminMapper.updatePassword(admin.getId(), encoded);
                    System.out.println("[AdminService] Admin密码已重置为默认密码");
                }
            } catch (Exception e) {
                // BCrypt解析失败，说明哈希格式不正确，需要重置
                String encoded = encoder.encode("admin123");
                adminMapper.updatePassword(admin.getId(), encoded);
                System.out.println("[AdminService] Admin密码哈希无效，已重置为默认密码");
            }
        } catch (Exception e) {
            System.err.println("[AdminService] 密码初始化失败: " + e.getMessage());
        }
    }

    public Map<String, Object> login(LoginDTO dto) {
        Admin admin = adminMapper.findByUsername(dto.getUsername());
        if (admin == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        // 使用BCrypt验证密码
        if (!encoder.matches(dto.getPassword(), admin.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(admin.getId(), admin.getUsername());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("nickname", admin.getNickname());
        result.put("avatar", admin.getAvatar());
        return result;
    }

    public Admin getInfo(Long adminId) {
        return adminMapper.findById(adminId);
    }
}
