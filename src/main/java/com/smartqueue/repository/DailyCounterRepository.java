package com.smartqueue.repository;

import com.smartqueue.entity.DailyCounter;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;

/**
 * This is the JPA equivalent of the original TokenDAO's manual
 * "INSERT ... ON DUPLICATE KEY UPDATE last_token = last_token + 1"
 * atomic upsert.
 *
 * Instead of a raw SQL upsert, we take a PESSIMISTIC_WRITE lock on the
 * row for (deptId, visitDate). This makes MySQL hold a row-level lock
 * (SELECT ... FOR UPDATE under the hood) so a second concurrent
 * transaction requesting the same dept+date blocks until the first
 * commits -- exactly the same race-condition protection, just
 * expressed declaratively instead of hand-written SQL.
 */
public interface DailyCounterRepository extends JpaRepository<DailyCounter, Integer> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM DailyCounter c WHERE c.deptId = :deptId AND c.visitDate = :visitDate")
    Optional<DailyCounter> findForUpdate(@Param("deptId") Integer deptId,
                                          @Param("visitDate") LocalDate visitDate);
}
