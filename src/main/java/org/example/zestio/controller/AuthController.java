package org.example.zestio.controller;

import lombok.RequiredArgsConstructor;
import org.example.zestio.config.JwtUtil;
import org.example.zestio.model.User;
import org.example.zestio.repository.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {
        // Kiểm tra trùng Username
        if (userRepository.existsByUsername(user.getUsername())) {
            return ResponseEntity.badRequest().body("Tên đăng nhập này đã có người dùng rồi!");
        }

        // Kiểm tra trùng Email (Đây chính là chỗ xử lý lỗi bạn vừa gặp)
        if (userRepository.existsByEmail(user.getEmail())) {
            return ResponseEntity.badRequest().body("Email này đã được đăng ký, Chanh dùng email khác nhé!");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("ROLE_USER");
        return ResponseEntity.ok(userRepository.save(user));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng này!"));

        // Kiểm tra mật khẩu thô từ React gửi lên với mật khẩu đã mã hóa trong DB
        if (passwordEncoder.matches(password, user.getPassword())) {
            String token = jwtUtil.generateToken(username);

            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("user", user); // Trả về thông tin user để React lưu lại
            return ResponseEntity.ok(response);
        }

        return ResponseEntity.status(401).body("Mật khẩu không đúng, kiểm tra lại nhé!");
    }
}
