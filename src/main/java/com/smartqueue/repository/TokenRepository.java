package com.smartqueue.repository;

import com.smartqueue.entity.Token;
import com.smartqueue.entity.TokenStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/**
 * Replaces TokenDAO's read/query methods. The buildJoinSql() +
 * mapFull() boilerplate from the original DAO is gone entirely --
 * Hibernate returns fully-populated Token objects (with lazy
 * Patient/Department/Doctor references) directly.
 */
public interface TokenRepository extends JpaRepository<Token, Integer> {

    // Old: getTodayWaiting()
    List<Token> findByStatusAndVisitDateOrderByDepartment_DeptIdAscTokenNumberAsc(
            TokenStatus status, LocalDate visitDate);

    // Old: getTodayByDept(deptId)
    List<Token> findByDepartment_DeptIdAndVisitDateOrderByTokenNumberAsc(
            Integer deptId, LocalDate visitDate);

    // Old: getRecentHistory() -> last 100, most recent first
    List<Token> findTop100ByOrderByGeneratedAtDesc();

    // Old: getByPatient(patientId)
    List<Token> findByPatient_PatientIdOrderByGeneratedAtDesc(Integer patientId);

    // Old: callNext() -- UPDATE tokens SET status='IN_PROGRESS', called_at=NOW()
    //      WHERE token_id = ? AND status='WAITING'
    @Modifying
    @Query("UPDATE Token t SET t.status = 'IN_PROGRESS', t.calledAt = CURRENT_TIMESTAMP " +
           "WHERE t.tokenId = :tokenId AND t.status = 'WAITING'")
    int callNext(@Param("tokenId") Integer tokenId);

    // Old: complete()
    @Modifying
    @Query("UPDATE Token t SET t.status = 'COMPLETED', t.completedAt = CURRENT_TIMESTAMP " +
           "WHERE t.tokenId = :tokenId AND t.status = 'IN_PROGRESS'")
    int complete(@Param("tokenId") Integer tokenId);

    // Old: cancel()
    @Modifying
    @Query("UPDATE Token t SET t.status = 'CANCELLED' " +
           "WHERE t.tokenId = :tokenId AND t.status IN ('WAITING','IN_PROGRESS')")
    int cancel(@Param("tokenId") Integer tokenId);

    // Old: getDailySummary() -- SELECT status, COUNT(*) GROUP BY status
    @Query("SELECT t.status, COUNT(t) FROM Token t WHERE t.visitDate = :today GROUP BY t.status")
    List<Object[]> countByStatusForDate(@Param("today") LocalDate today);
}
