package org.example.zestio.repository;

import org.example.zestio.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Hiện tại chỉ cần các hàm cơ bản của JpaRepository là đủ dùng rồi

}