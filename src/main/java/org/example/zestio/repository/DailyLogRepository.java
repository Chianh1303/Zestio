package org.example.zestio.repository;

import org.example.zestio.model.DailyLog;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DailyLogRepository extends JpaRepository<DailyLog, Long> {
    // Lấy danh sách món đã ăn của 1 user trong 1 ngày cụ thể
    List<DailyLog> findByUserIdAndLogDate(Long userId, LocalDate date);
}
