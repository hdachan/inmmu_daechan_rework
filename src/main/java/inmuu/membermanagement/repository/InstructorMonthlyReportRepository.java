package inmuu.membermanagement.repository;

import inmuu.membermanagement.controller.api.management.staffs.dto.SalaryTotalSummaryDTO;
import inmuu.membermanagement.controller.web.management.staffs.dto.InstructorManageListDTO;
import inmuu.membermanagement.entity.InstructorMonthlyReport;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InstructorMonthlyReportRepository extends JpaRepository<InstructorMonthlyReport, Long> {


    //과거 월말 결산 데이터 조회
    @Query(
            value = """
        SELECT new inmuu.membermanagement.controller.web.management.staffs.dto.InstructorManageListDTO(
            r.branchId,
            r.staffId,
            r.staffName,
            s.bankName,
            s.accountNumber,
            r.loginId,
            r.baseRate,
            r.extraPay,
            r.needPayOrPaidCount,
            r.dropCount,
            r.holdingCount,
            r.oneHourCount,
            r.thirtyMinCount,
            r.recording,
            r.uni,
            r.theory,
            r.oneDay,
            r.regTrialLessonCount,
            r.notRegTrialLessonCount,
            r.incentive1,
            r.incentive2,
            r.incentive3,
            r.incentive4
        )
        FROM InstructorMonthlyReport r
        JOIN Staff s ON s.staffId = r.staffId
        WHERE r.branchId = :branchId
          AND r.reportYear = :year
          AND r.reportMonth = :month
          AND s.deletedAt IS NULL
          AND (:staffName IS NULL OR s.staffName LIKE CONCAT('%', :staffName, '%'))
    """,
            countQuery = """
        SELECT COUNT(r)
        FROM InstructorMonthlyReport r
        WHERE r.branchId = :branchId
          AND r.reportYear = :year
          AND r.reportMonth = :month
    """
    )
    Page<InstructorManageListDTO> findManageList(
            @Param("branchId") Long branchId,
            @Param("year") Integer year,
            @Param("month") Integer month,
            @Param("staffName") String staffName,
            Pageable pageable
    );

    @Query("""
    SELECT new inmuu.membermanagement.controller.web.management.staffs.dto.InstructorManageListDTO(
        r.branchId, r.staffId, r.staffName, s.bankName, s.accountNumber,
        r.loginId, r.baseRate, r.extraPay, r.needPayOrPaidCount,
        r.dropCount, r.holdingCount, r.oneHourCount, r.thirtyMinCount,
        r.recording, r.uni, r.theory, r.oneDay ,r.regTrialLessonCount,
        r.notRegTrialLessonCount, r.incentive1, r.incentive2, r.incentive3, r.incentive4
    )
    FROM InstructorMonthlyReport r
    JOIN Staff s ON s.staffId = r.staffId
    WHERE r.branchId = :branchId
      AND r.reportYear = :year
      AND r.reportMonth = :month
      AND s.deletedAt IS NULL
      AND (:staffName IS NULL OR s.staffName LIKE CONCAT('%', :staffName, '%'))
    ORDER BY s.staffName ASC
""")
    List<InstructorManageListDTO> findManageListNoPaging(
            @Param("branchId") Long branchId,
            @Param("year") Integer year,
            @Param("month") Integer month,
            @Param("staffName") String staffName
    );


    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
        INSERT INTO instructor_monthly_report
          (branch_id, login_id, staff_id, report_year, report_month, extra_pay, staff_name)
        VALUES
          (:branchId, :loginId ,:staffId, :year, :month, :extraPay, :staffName)
        ON DUPLICATE KEY UPDATE
          extra_pay = VALUES(extra_pay)
        """, nativeQuery = true)
    void upsertExtraPay(
            @Param("branchId") long branchId,
            @Param("staffId")  long staffId,
            @Param("year")     int year,
            @Param("month")    int month,
            @Param("extraPay")   int extraPay,
            @Param("loginId")   String loginId,
            @Param("staffName")   String staffName
    );

    List<InstructorMonthlyReport> findAllByReportYearAndReportMonth(
            int reportYear,
            int reportMonth
    );

    Optional<InstructorMonthlyReport>
    findByStaffIdAndReportYearAndReportMonth(
            Long staffId,
            Integer reportYear,
            Integer reportMonth
    );

    Optional<InstructorMonthlyReport>
    findByStaffIdAndBranchIdAndLoginIdAndReportYearAndReportMonth(
            Long staffId,
            Long branchId,
            String loginId,
            Integer reportYear,
            Integer reportMonth
    );


    @Query("""
SELECT new inmuu.membermanagement.controller.api.management.staffs.dto.SalaryTotalSummaryDTO(

    CAST(SUM(
        COALESCE(r.oneHourCount,0) * COALESCE(r.baseRate,0)
      + COALESCE(r.thirtyMinCount,0) * 10000
      + COALESCE(r.recording,0) * (COALESCE(r.baseRate,0) + 2000)
      + COALESCE(r.uni,0) * 35000
      + COALESCE(r.theory,0) * 25000
      + COALESCE(r.regTrialLessonCount,0) * 10000
      + COALESCE(r.notRegTrialLessonCount,0) * 5000
      + (COALESCE(r.incentive1,0) + COALESCE(r.incentive3,0)) * 10000
      + (COALESCE(r.incentive2,0) + COALESCE(r.incentive4,0)) * 20000
      + COALESCE(r.extraPay, 0)
    ) AS long),

    CAST(ROUND(SUM(
        (
            COALESCE(r.oneHourCount,0) * COALESCE(r.baseRate,0)
          + COALESCE(r.thirtyMinCount,0) * 10000
          + COALESCE(r.recording,0) * (COALESCE(r.baseRate,0) + 2000)
          + COALESCE(r.uni,0) * 35000
          + COALESCE(r.theory,0) * 25000
          + COALESCE(r.regTrialLessonCount,0) * 10000
          + COALESCE(r.notRegTrialLessonCount,0) * 5000
          + (COALESCE(r.incentive1,0) + COALESCE(r.incentive3,0)) * 10000
          + (COALESCE(r.incentive2,0) + COALESCE(r.incentive4,0)) * 20000
          + COALESCE(r.extraPay, 0)
        ) * 0.033
    )) AS long),

    CAST(SUM(
        (
            COALESCE(r.oneHourCount,0) * COALESCE(r.baseRate,0)
          + COALESCE(r.thirtyMinCount,0) * 10000
          + COALESCE(r.recording,0) * (COALESCE(r.baseRate,0) + 2000)
          + COALESCE(r.uni,0) * 35000
          + COALESCE(r.theory,0) * 25000
          + COALESCE(r.regTrialLessonCount,0) * 10000
          + COALESCE(r.notRegTrialLessonCount,0) * 5000
          + (COALESCE(r.incentive1,0) + COALESCE(r.incentive3,0)) * 10000
          + (COALESCE(r.incentive2,0) + COALESCE(r.incentive4,0)) * 20000
          + COALESCE(r.extraPay, 0)
        )
        - ROUND((
            COALESCE(r.oneHourCount,0) * COALESCE(r.baseRate,0)
          + COALESCE(r.thirtyMinCount,0) * 10000
          + COALESCE(r.recording,0) * (COALESCE(r.baseRate,0) + 2000)
          + COALESCE(r.uni,0) * 35000
          + COALESCE(r.theory,0) * 25000
          + COALESCE(r.regTrialLessonCount,0) * 10000
          + COALESCE(r.notRegTrialLessonCount,0) * 5000
          + (COALESCE(r.incentive1,0) + COALESCE(r.incentive3,0)) * 10000
          + (COALESCE(r.incentive2,0) + COALESCE(r.incentive4,0)) * 20000
          + COALESCE(r.extraPay, 0)
        ) * 0.033)
    ) AS long),
    
        CAST(SUM(COALESCE(r.needPayOrPaidCount, 0)) AS long),
        CAST(SUM(COALESCE(r.dropCount, 0)) AS long),
        CAST(SUM(COALESCE(r.holdingCount, 0)) AS long)
    
)
FROM InstructorMonthlyReport r
JOIN Staff s ON s.staffId = r.staffId
WHERE r.branchId = :branchId
  AND r.reportYear = :year
  AND r.reportMonth = :month
  AND s.role = 'INSTRUCTOR'
""")
    SalaryTotalSummaryDTO getSalaryTotalSummary(
            @Param("branchId") Long branchId,
            @Param("year") int year,
            @Param("month") int month
    );
}
