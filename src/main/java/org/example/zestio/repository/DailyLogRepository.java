package org.example.zestio.repository;

import org.example.zestio.model.DailyLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface DailyLogRepository extends JpaRepository<DailyLog, Long> {
    // Lấy danh sách món đã ăn của 1 user trong 1 ngày cụ thể
    List<DailyLog> findByUserIdAndLogDate(Long userId, LocalDate date);
    Optional<DailyLog> findByUserIdAndFoodIdAndLogDate(Long userId, Long foodId, LocalDate date);

    @Query("SELECT l.logDate, SUM(l.totalCalories) " +
            "FROM DailyLog l " +
            "WHERE l.user.id = :userId AND l.logDate >= :startDate " +
            "GROUP BY l.logDate ORDER BY l.logDate ASC")
    List<Object[]> getWeeklyCalories(@Param("userId") Long userId, @Param("startDate") LocalDate startDate);
}
