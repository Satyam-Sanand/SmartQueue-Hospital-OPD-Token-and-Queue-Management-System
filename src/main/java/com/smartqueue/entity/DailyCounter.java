package com.smartqueue.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Same purpose as the original raw-JDBC daily_counter table:
 * tracks the last-issued token number per department, per day,
 * so numbering restarts at 1 every midnight.
 *
 * The uniqueness constraint (dept_id, visit_date) is what makes
 * "INSERT ... ON DUPLICATE KEY UPDATE" (or, here, a pessimistic
 * lock + update) race-condition-safe.
 */
@Entity
@Table(name = "daily_counter",
       uniqueConstraints = @UniqueConstraint(name = "uq_dept_date", columnNames = {"dept_id", "visit_date"}))
@Getter
@Setter
@NoArgsConstructor
public class DailyCounter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "counter_id")
    private Integer counterId;

    @Column(name = "dept_id", nullable = false)
    private Integer deptId;

    @Column(name = "visit_date", nullable = false)
    private LocalDate visitDate;

    @Column(name = "last_token")
    private Integer lastToken = 0;
}
