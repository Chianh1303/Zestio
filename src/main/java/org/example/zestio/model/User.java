package org.example.zestio.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username; // Thêm cái này để khớp với AuthController

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password; // Chỗ này sẽ lưu mật khẩu đã mã hóa

    private String role = "ROLE_USER"; // Nên để "ROLE_USER" để Spring Security dễ nhận diện

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // Nếu Chanh có bảng UserProfile riêng
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonIgnore
    private UserProfile profile;
}