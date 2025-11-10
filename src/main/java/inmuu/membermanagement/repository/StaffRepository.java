package inmuu.membermanagement.repository;

import inmuu.membermanagement.controller.api.instructor.dto.PayCountDTO;
import inmuu.membermanagement.controller.web.management.staffs.dto.InstructorManageListDTO;
import inmuu.membermanagement.dto.StaffDTO;
import inmuu.membermanagement.entity.Staff;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StaffRepository extends JpaRepository<Staff, Long> {

    Optional<Staff> findByLoginId (String loginId);

    boolean existsByLoginId (String loginId);

    boolean existsByPhoneHash(String phoneHash);

    @Query("SELECT new inmuu.membermanagement.dto.StaffDTO(s.staffId, s.staffName, s.role) " +
            "FROM Staff s " +
            "WHERE s.branch.branchId = :branchId " +
            "AND s.deletedAt IS NULL " +
            "ORDER BY s.staffName ASC "

    )
    List<StaffDTO> findStaffDTOByBranch(@Param("branchId") Long branchId);



    @Query("""
    SELECT new inmuu.membermanagement.controller.web.management.staffs.dto.InstructorManageListDTO(
        s.branch.branchId,
        s.staffId, s.staffName, s.bankName, s.accountNumber ,s.loginId, s.baseRate, r.extraPay,
        COUNT(DISTINCT CASE WHEN c.classStatus IN ('NEED_PAY', 'PAID') AND c.course.courseId <> 11 THEN c.classId END),

        COUNT(DISTINCT CASE WHEN c.classStatus IN('DROP') 
            AND YEAR(c.dropAt) = :year
            AND MONTH(c.dropAt) = :month THEN c.classId END),

        COUNT(DISTINCT CASE WHEN c.classStatus = 'HOLDING' THEN c.classId END),

        COUNT(DISTINCT CASE WHEN ch.classDuration = 'ONE_HOUR' 
            AND YEAR(ch.attendedAt)  = :year
            AND MONTH(ch.attendedAt) = :month THEN ch.id END),

        COUNT(DISTINCT CASE WHEN ch.classDuration = 'THIRTY_MIN'
            AND YEAR(ch.attendedAt) = :year
            AND MONTH(ch.attendedAt) = :month THEN ch.id END),
            
        COUNT(DISTINCT CASE WHEN ch.classDuration = 'RECORDING' 
            AND YEAR(ch.attendedAt) = :year 
            AND MONTH(ch.attendedAt) = :month THEN ch.id END),

        COUNT(DISTINCT CASE WHEN ch.classDuration = 'UNI'
            AND YEAR(ch.attendedAt) = :year 
            AND MONTH(ch.attendedAt) = :month THEN ch.id END),
            
        COUNT(DISTINCT CASE WHEN ch.classDuration = 'THEORY'
        AND YEAR(ch.attendedAt) = :year 
        AND MONTH(ch.attendedAt) = :month THEN ch.id END),
        
        COUNT(DISTINCT CASE WHEN ch.classDuration = 'ONEDAY'
        AND YEAR(ch.attendedAt) = :year 
        AND MONTH(ch.attendedAt) = :month THEN ch.id END),

        COUNT(DISTINCT CASE WHEN u.trialStaff.staffId = s.staffId
            AND u.regStatus = 'REG'
            AND YEAR(u.joinAt) = :year
            AND MONTH(u.joinAt) = :month
            AND u.trialCourse.courseId != 11 
            THEN u.userId END),

        COUNT(DISTINCT CASE WHEN u.trialStaff.staffId = s.staffId
            AND u.regStatus IN ('NOT_REG', 'REG_LATER')
            AND YEAR(u.joinAt) = :year
            AND MONTH(u.joinAt) = :month 
            AND u.trialCourse.courseId != 11
            THEN u.userId END),

        COUNT(DISTINCT CASE WHEN ch.classDuration IN ('ONE_HOUR', 'RECORDING', 'UNI', 'THEORY')
            AND ch.roundFirst = 3 AND ch.roundSecond = 4 
            AND YEAR(ch.attendedAt) = :year 
            AND MONTH(ch.attendedAt) = :month THEN ch.id END),

        COUNT(DISTINCT CASE WHEN ch.classDuration IN ('ONE_HOUR', 'RECORDING', 'UNI', 'THEORY')
            AND ch.roundFirst >= 6 AND MOD(ch.roundFirst, 3) = 0 
            AND ch.roundSecond = 4 
            AND YEAR(ch.attendedAt) = :year 
            AND MONTH(ch.attendedAt) = :month THEN ch.id END),

        COUNT(DISTINCT CASE WHEN ch.classDuration = 'THIRTY_MIN' 
            AND ch.roundFirst = 3 AND ch.roundSecond = 4 
            AND YEAR(ch.attendedAt) = :year 
            AND MONTH(ch.attendedAt) = :month THEN ch.id END),

        COUNT(DISTINCT CASE WHEN ch.classDuration = 'THIRTY_MIN'
            AND ch.roundFirst >= 6 AND MOD(ch.roundFirst, 3) = 0
            AND ch.roundSecond = 4 
            AND YEAR(ch.attendedAt) = :year 
            AND MONTH(ch.attendedAt) = :month THEN ch.id END)
    )
    FROM Staff s
    LEFT JOIN InstructorMonthlyReport r
              ON r.staffId    = s.staffId
             AND r.branchId   = :branchId
             AND r.reportYear = :year
             AND r.reportMonth= :month
    LEFT JOIN ClassEntity c ON c.staff.staffId = s.staffId
    LEFT JOIN ClassHistory ch ON c.classId = ch.classEntity.classId
    LEFT JOIN User u ON u.trialStaff.staffId = s.staffId
    WHERE s.branch.branchId = :branchId
    AND (:staffName IS NULL OR s.staffName LIKE CONCAT('%', :staffName, '%'))
    AND s.deletedAt IS NULL
    AND s.role = 'INSTRUCTOR'
    GROUP BY s.branch.branchId, s.staffId, s.staffName, s.bankName, s.accountNumber ,s.loginId, s.baseRate, r.extraPay
""")
    Page<InstructorManageListDTO> findAllStaffManagement(@Param("branchId") Long branchId,
                                                         @Param("year")     int year,
                                                         @Param("month")    int month,
                                                         @Param("staffName") String staffName,
                                                         Pageable pageable);






    @Query("""
SELECT new inmuu.membermanagement.controller.api.instructor.dto.PayCountDTO(
    s.staffId,

    COUNT(DISTINCT CASE WHEN c.classStatus IN ('NEED_PAY', 'PAID') AND c.course.courseId <> 11 THEN c.classId END),

    COUNT(DISTINCT CASE WHEN c.classStatus = 'DROP'
        AND YEAR(c.dropAt) = YEAR(CURRENT_DATE)
        AND MONTH(c.dropAt) = MONTH(CURRENT_DATE) THEN c.classId END),

    COUNT(DISTINCT CASE WHEN c.classStatus = 'HOLDING' THEN c.classId END),

    COUNT(DISTINCT CASE WHEN ch.classDuration = 'ONE_HOUR'
        AND YEAR(ch.attendedAt) = YEAR(CURRENT_DATE)
        AND MONTH(ch.attendedAt) = MONTH(CURRENT_DATE) THEN ch.id END),

    COUNT(DISTINCT CASE WHEN ch.classDuration = 'THIRTY_MIN'
        AND YEAR(ch.attendedAt) = YEAR(CURRENT_DATE)
        AND MONTH(ch.attendedAt) = MONTH(CURRENT_DATE) THEN ch.id END),

    COUNT(DISTINCT CASE WHEN ch.classDuration = 'RECORDING'
        AND YEAR(ch.attendedAt) = YEAR(CURRENT_DATE)
        AND MONTH(ch.attendedAt) = MONTH(CURRENT_DATE) THEN ch.id END),
        
    COUNT(DISTINCT CASE WHEN ch.classDuration = 'UNI'
        AND YEAR(ch.attendedAt) = YEAR(CURRENT_DATE)
        AND MONTH(ch.attendedAt) = MONTH(CURRENT_DATE) THEN ch.id END),
        
    COUNT(DISTINCT CASE WHEN ch.classDuration = 'THEORY'
        AND YEAR(ch.attendedAt) = YEAR(CURRENT_DATE)
        AND MONTH(ch.attendedAt) = MONTH(CURRENT_DATE) THEN ch.id END),

    COUNT(DISTINCT CASE WHEN ch.classDuration IN ('ONE_HOUR', 'RECORDING', 'UNI', 'THEORY')
        AND ch.roundFirst = 3 AND ch.roundSecond = 4
        AND YEAR(ch.attendedAt) = YEAR(CURRENT_DATE)
        AND MONTH(ch.attendedAt) = MONTH(CURRENT_DATE) THEN ch.id END),

    COUNT(DISTINCT CASE WHEN ch.classDuration IN ('ONE_HOUR', 'RECORDING', 'UNI', 'THEORY')
        AND ch.roundFirst >= 6 AND MOD(ch.roundFirst, 3) = 0
        AND ch.roundSecond = 4
        AND YEAR(ch.attendedAt) = YEAR(CURRENT_DATE)
        AND MONTH(ch.attendedAt) = MONTH(CURRENT_DATE) THEN ch.id END),

    COUNT(DISTINCT CASE WHEN ch.classDuration = 'THIRTY_MIN'
        AND ch.roundFirst = 3 AND ch.roundSecond = 4
        AND YEAR(ch.attendedAt) = YEAR(CURRENT_DATE)
        AND MONTH(ch.attendedAt) = MONTH(CURRENT_DATE) THEN ch.id END),

    COUNT(DISTINCT CASE WHEN ch.classDuration = 'THIRTY_MIN'
        AND ch.roundFirst >= 6 AND MOD(ch.roundFirst, 3) = 0
        AND ch.roundSecond = 4
        AND YEAR(ch.attendedAt) = YEAR(CURRENT_DATE)
        AND MONTH(ch.attendedAt) = MONTH(CURRENT_DATE) THEN ch.id END)
)
FROM Staff s
LEFT JOIN ClassEntity c ON c.staff.staffId = s.staffId
LEFT JOIN ClassHistory ch ON ch.classEntity.classId = c.classId
WHERE s.staffId = :staffId
AND s.deletedAt IS NULL
AND s.role = 'INSTRUCTOR'
GROUP BY s.staffId
""")
    Optional<PayCountDTO> getInstructorPayCountForCurrentMonth(@Param("staffId") Long staffId);

}
