package inmuu.membermanagement.repository;

import inmuu.membermanagement.controller.api.instructor.dto.OneDayClassListDTO;
import inmuu.membermanagement.controller.api.management.classes.dto.ClassStatusDTO;
import inmuu.membermanagement.controller.web.management.classes.dto.SessionFormDTO;
import inmuu.membermanagement.controller.api.management.classes.dto.ClassEditDTO;
import inmuu.membermanagement.entity.ClassEntity;
import inmuu.membermanagement.enums.ClassDurationEnum;
import inmuu.membermanagement.enums.ClassStatusEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClassRepository extends JpaRepository<ClassEntity, Long> {

    @Query("""
        SELECT new inmuu.membermanagement.controller.api.management.classes.dto.ClassStatusDTO(
          SUM(CASE WHEN c.classStatus = inmuu.membermanagement.enums.ClassStatusEnum.NEED_PAY THEN 1 ELSE 0 END),
          SUM(CASE WHEN c.classStatus = inmuu.membermanagement.enums.ClassStatusEnum.PAID     THEN 1 ELSE 0 END),
          SUM(CASE 
                WHEN c.classStatus = inmuu.membermanagement.enums.ClassStatusEnum.DROP
                 AND FUNCTION('YEAR', c.dropAt)  = FUNCTION('YEAR', CURRENT_DATE)
                 AND FUNCTION('MONTH', c.dropAt) = FUNCTION('MONTH', CURRENT_DATE)
                THEN 1 ELSE 0 
              END),
          SUM(CASE WHEN c.classStatus = inmuu.membermanagement.enums.ClassStatusEnum.HOLDING THEN 1 ELSE 0 END)
          )
        FROM ClassEntity c
        WHERE c.branch.branchId = :branchId
        """)
    ClassStatusDTO findClassStatusCounts(@Param("branchId") Long branchId);



    @EntityGraph(attributePaths = {"user", "course", "staff"})
    @Query("""
    SELECT c FROM ClassEntity c
    WHERE c.branch.branchId = :branchId
    AND (:searchTerm IS NULL OR c.user.username LIKE CONCAT('%', :searchTerm, '%') OR c.classMemo LIKE CONCAT('%', :searchTerm, '%') OR c.staff.staffName LIKE CONCAT ('%', :searchTerm, '%') OR c.user.phone LIKE CONCAT('%', :searchTerm, '%'))
    AND (:courseId IS NULL OR c.course.courseId = :courseId)
    AND (:staffId IS NULL OR c.staff.staffId = :staffId)
    AND (:classStatus IS NULL OR c.classStatus = :classStatus)
    AND (:classDuration IS NULL OR c.classDuration = :classDuration)
    AND (
        (:month IS NOT NULL AND c.classStatus IN ('DROP', 'HOLDING', 'NEED_PAY', 'PAID', 'REASSIGNMENT') 
            AND FUNCTION('YEAR', c.dropAt) = FUNCTION('YEAR', :month) 
            AND FUNCTION('MONTH', c.dropAt) = FUNCTION('MONTH', :month))
        OR (:month IS NULL AND c.classStatus IN ('NEED_PAY', 'PAID','DROP', 'HOLDING','REASSIGNMENT' ))
    )
    ORDER BY
            CASE c.classStatus
                WHEN 'NEED_PAY' THEN 1
                WHEN 'PAID' THEN 2
                WHEN 'HOLDING' THEN 3
                WHEN 'DROP' THEN 4
                ELSE 5
            END
""")
    Page<ClassEntity> findClassesWithMonthFilter(
            @Param("branchId") Long branchId,
            @Param("searchTerm") String searchTerm,
            @Param("courseId") Long courseId,
            @Param("staffId") Long staffId,
            @Param("classStatus") ClassStatusEnum classStatus,
            @Param("classDuration") ClassDurationEnum classDuration,
            @Param("month") LocalDate month,
            Pageable pageable
    );

    //강사 출석부 리스트
    // 1️⃣ 먼저 ID만 페이징 처리하여 가져옴
    @Query("""
    SELECT c.classId
    FROM ClassEntity c
    WHERE c.staff.staffId = :staffId
      AND c.course.courseId <> 11
      AND (:searchTerm IS NULL OR c.user.username LIKE %:searchTerm%)
      AND (
          (:yearParam IS NULL AND :monthParam IS NULL AND (
              (c.classStatus IN ('NEED_PAY','PAID','REASSIGNMENT')) OR
              (c.classStatus IN ('HOLDING','DROP')
                  AND FUNCTION('YEAR', c.dropAt) = FUNCTION('YEAR', CURRENT_DATE)
                  AND FUNCTION('MONTH', c.dropAt) = FUNCTION('MONTH', CURRENT_DATE)
              )
          ))
            OR (:yearParam IS NOT NULL AND :monthParam IS NOT NULL
                      AND (
                          (c.classStatus IN ('HOLDING','DROP')
                           AND FUNCTION('YEAR', c.dropAt) = :yearParam
                           AND FUNCTION('MONTH', c.dropAt) = :monthParam
                          )
                      )
                )
             )
    ORDER BY c.startAt DESC
""")
    Page<Long> findClassIdsByStaffId(
            @Param("searchTerm") String searchTerm,
            @Param("yearParam")   Integer yearParam,
            @Param("monthParam")  Integer monthParam,
            @Param("staffId") Long staffId,
            Pageable pageable
    );


    // 2️⃣ ID 리스트를 사용하여 JOIN FETCH로 데이터 가져옴
    @Query("""
    SELECT c FROM ClassEntity c
    JOIN FETCH c.user u
    JOIN FETCH c.course co
    WHERE c.classId IN :classIds
    ORDER BY c.startAt DESC 
    
""")
    List<ClassEntity> findClassesWithDetails(@Param("classIds") List<Long> classIds);

    @Query("""
        SELECT new inmuu.membermanagement.controller.api.management.classes.dto.ClassEditDTO(
            c.classId, 
            c.classMemo,
            c.classStatus,
            c.course.courseId,
            c.classDuration
        )
        FROM ClassEntity c
        WHERE c.classId = :classId
    """)
    Optional<ClassEditDTO> findClassMemoAndStatus(@Param("classId") Long classId);

    @Query("""
    SELECT new inmuu.membermanagement.controller.web.management.classes.dto.SessionFormDTO(
        c.classId,
        u.username,
        c.course.courseName,
        s.staffName
    )
    FROM ClassEntity c
    JOIN c.user u
    JOIN c.course co
    JOIN c.staff s
    WHERE c.classId = :classId
""")
    Optional<SessionFormDTO> findSessionFormByClassId(@Param("classId") Long classId);

    @Query("""
        SELECT c FROM ClassEntity c
        JOIN FETCH c.user u
        JOIN FETCH c.course co
        WHERE c.staff.staffId = :staffId
        AND c.classStatus IN ('DROP', 'HOLDING')
    """)
    List<ClassEntity> findDropAndHoldingClasses(@Param("staffId") Long staffId);

        @Query("""
        SELECT COUNT(c) > 0
        FROM ClassEntity c
        WHERE c.staff.staffId = :staffId
        AND c.classStatus IN ('NEED_PAY', 'PAID')
    """)
    boolean existsActiveClassByStaffId(@Param("staffId") Long staffId);


    @Query("""
        SELECT new inmuu.membermanagement.controller.api.instructor.dto.OneDayClassListDTO(
            ce.staff.staffId,
            u.username,
            ce.startAt
        )
        FROM ClassEntity ce
        JOIN ce.user u
        WHERE ce.staff.staffId      = :staffId
          AND ce.course.courseId    = 11
          AND ce.startAt BETWEEN :startDate AND :endDate
          AND ce.deletedAt IS NULL
    """)
    List<OneDayClassListDTO> findOneDayClassesByStaffAndPeriod(
            @Param("staffId")   Long staffId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate")   LocalDate endDate
    );

    @Query("""
        SELECT COUNT(c) > 0
        FROM ClassEntity c
        WHERE c.user.userId = :userId
        AND c.deletedAt IS NULL
        """)
    boolean existsActiveClassByUserId(@Param("userId") Long userId);

}