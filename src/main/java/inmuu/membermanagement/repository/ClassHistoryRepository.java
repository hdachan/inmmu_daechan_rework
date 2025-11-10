package inmuu.membermanagement.repository;

import inmuu.membermanagement.controller.api.instructor.dto.ClassHistoryListDTO;
import inmuu.membermanagement.entity.ClassEntity;
import inmuu.membermanagement.entity.ClassHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClassHistoryRepository extends JpaRepository<ClassHistory, Long> {

    //강사 > 클래스 히스토리 조회
    @Query("""
        SELECT new inmuu.membermanagement.controller.api.instructor.dto.ClassHistoryListDTO(
            ch.id,
            ch.attendanceStatus,
            ch.attendedAt,
            ch.classDuration,
            ch.round
        )
        FROM ClassHistory ch
        WHERE ch.classEntity.classId = :classId
            AND ch.attendedAt BETWEEN :startDate AND :endDate
        ORDER BY ch.attendedAt DESC, ch.id DESC
    """)
   List<ClassHistoryListDTO> getClassHistoryByClassId(@Param("classId") Long classId,
                                                      @Param("startDate") LocalDate startDate,
                                                      @Param("endDate") LocalDate endDate);


//출석체크시 가장 최근 행 조회
    @Query("""
    SELECT ch FROM ClassHistory ch
    WHERE ch.classEntity.classId = :classId
    ORDER BY ch.roundFirst DESC, ch.roundSecond DESC
    LIMIT 1
""")
    Optional<ClassHistory> findLatestByClassId(@Param("classId") Long classId);

    List<ClassHistory> findAllByClassEntityAndDeletedAtIsNull(ClassEntity classEntity);

    @Query("""
            SELECT COUNT(ch) > 0
            FROM ClassHistory ch
            WHERE ch.classEntity.classId = :classId
            AND YEAR(ch.attendedAt) = YEAR(CURRENT_DATE)
            AND MONTH(ch.attendedAt) = MONTH(CURRENT_DATE)
        """)
    boolean existsThisMonthHistory(@Param("classId") Long classId);

}