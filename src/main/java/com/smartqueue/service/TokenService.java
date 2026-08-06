package com.smartqueue.service;

import com.smartqueue.entity.*;
import com.smartqueue.repository.DailyCounterRepository;
import com.smartqueue.repository.TokenRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Replaces TokenDAO's transactional logic.
 *
 * Old approach: manual con.setAutoCommit(false), try/catch/rollback,
 * finally-close, all written out by hand in generateToken().
 *
 * New approach: @Transactional lets Spring manage the transaction
 * boundary declaratively. If ANY exception is thrown inside this
 * method, Spring automatically rolls back the entire transaction --
 * no manual rollback() or finally-block needed.
 */
@Service
@RequiredArgsConstructor
public class TokenService {

    private final TokenRepository tokenRepository;
    private final DailyCounterRepository dailyCounterRepository;
    private final PatientService patientService;
    private final DepartmentService departmentService;
    private final DoctorService doctorService;

    /**
     * Combines PatientDAO.insert() + TokenDAO.generateToken() from the
     * original project into a single transactional operation: saves
     * the new patient, then immediately issues their token. If token
     * generation fails for any reason, the patient insert is rolled
     * back too -- something the original two-DAO-call version had to
     * handle manually inside one shared Connection/transaction.
     */
    @Transactional
    public Token generateTokenForNewPatient(Patient patient, Integer deptId, Integer doctorId) {
        Patient saved = patientService.save(patient);
        return generateToken(saved.getPatientId(), deptId, doctorId);
    }

    /**
     * Atomically generates the next token number for (dept, today)
     * and creates the Token row.
     *
     * Race-condition safety: findForUpdate() takes a pessimistic
     * (row-level) lock on the DailyCounter row for this dept+date.
     * If two receptionists submit at the same instant, the second
     * transaction blocks at this line until the first commits --
     * identical guarantee to the original's atomic SQL upsert.
     */
    @Transactional
    public Token generateToken(Integer patientId, Integer deptId, Integer doctorId) {
        LocalDate today = LocalDate.now();

        // 1 & 2. Lock (or create) the counter row, then increment it.
        DailyCounter counter = dailyCounterRepository.findForUpdate(deptId, today)
                .orElseGet(() -> {
                    DailyCounter c = new DailyCounter();
                    c.setDeptId(deptId);
                    c.setVisitDate(today);
                    c.setLastToken(0);
                    return c;
                });
        counter.setLastToken(counter.getLastToken() + 1);
        dailyCounterRepository.save(counter);
        int tokenNumber = counter.getLastToken();

        // 3. Build and insert the Token row.
        Token token = new Token();
        token.setTokenNumber(tokenNumber);
        token.setPatient(patientService.getReferenceById(patientId));
        token.setDepartment(departmentService.getReferenceById(deptId));
        token.setDoctor(doctorService.getReferenceById(doctorId));
        token.setStatus(TokenStatus.WAITING);
        token.setVisitDate(today);

        // Commit happens automatically when this method returns successfully;
        // rollback happens automatically if an exception propagates out.
        return tokenRepository.save(token);
    }

    // ── Queue queries (replace TokenDAO's read methods) ────────

    @Transactional(readOnly = true)
    public List<Token> getTodayWaiting() {
        return tokenRepository.findByStatusAndVisitDateOrderByDepartment_DeptIdAscTokenNumberAsc(
                TokenStatus.WAITING, LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<Token> getTodayByDept(Integer deptId) {
        return tokenRepository.findByDepartment_DeptIdAndVisitDateOrderByTokenNumberAsc(
                deptId, LocalDate.now());
    }

    @Transactional(readOnly = true)
    public List<Token> getRecentHistory() {
        return tokenRepository.findTop100ByOrderByGeneratedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<Token> getByPatient(Integer patientId) {
        return tokenRepository.findByPatient_PatientIdOrderByGeneratedAtDesc(patientId);
    }

    // ── Status transitions ──────────────────────────────────────

    @Transactional
    public boolean callNext(Integer tokenId) {
        return tokenRepository.callNext(tokenId) > 0;
    }

    @Transactional
    public boolean complete(Integer tokenId) {
        return tokenRepository.complete(tokenId) > 0;
    }

    @Transactional
    public boolean cancel(Integer tokenId) {
        return tokenRepository.cancel(tokenId) > 0;
    }

    // ── Dashboard stats ─────────────────────────────────────────

    @Transactional(readOnly = true)
    public Map<TokenStatus, Long> getDailySummary() {
        Map<TokenStatus, Long> stats = new EnumMap<>(TokenStatus.class);
        for (TokenStatus s : TokenStatus.values()) stats.put(s, 0L);

        List<Object[]> rows = tokenRepository.countByStatusForDate(LocalDate.now());
        for (Object[] row : rows) {
            stats.put((TokenStatus) row[0], (Long) row[1]);
        }
        return stats;
    }

    @Transactional(readOnly = true)
    public Token getById(Integer tokenId) {
        return tokenRepository.findById(tokenId)
                .orElseThrow(() -> new EntityNotFoundException("Token not found: " + tokenId));
    }
}
