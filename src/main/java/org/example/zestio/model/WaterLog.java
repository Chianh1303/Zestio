package org.example.zestio.model;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;

@Entity
@Table(name = "water_logs")
@Data
public class WaterLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private Integer amount; // Lượng nước uống (ml), ví dụ: 250
    private LocalDate logDate = LocalDate.now();
}
