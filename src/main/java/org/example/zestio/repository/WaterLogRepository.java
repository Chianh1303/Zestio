package org.example.zestio.repository;

import org.example.zestio.model.WaterLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface WaterLogRepository extends JpaRepository<WaterLog, Long> {
    // Tìm tất cả các lần uống nước của User trong ngày hôm nay
    List<WaterLog> findByUserIdAndLogDate(Long userId, LocalDate date);
}
