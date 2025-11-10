package inmuu.membermanagement.repository;

import inmuu.membermanagement.dto.SessionBalanceProjection;
import inmuu.membermanagement.entity.ClassEntity;
import inmuu.membermanagement.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InmuuSessionRepository extends JpaRepository<Session, Long> {


    @Query("""
        SELECT s FROM Session s WHERE s.classEntity.classId = :classId
    """)
    Optional<Session> findByClassId(@Param("classId") Long classId);

    @Query("""
        SELECT s.balance FROM Session s WHERE s.classEntity.classId = :classId
    """)
    Optional<Integer> getSessionBalanceByClassId(@Param("classId") Long classId);

//네이티브 쿼리
@Query(value = """
        SELECT
          s.class_id     AS classId,
          MAX(s.balance) AS balance,
             SUM(
                  CASE
                    WHEN YEAR(ch.attended_at)  = YEAR(CURDATE())
                      AND MONTH(ch.attended_at) = MONTH(CURDATE())
                    THEN 1
                    ELSE 0
                  END
                )               AS totalClassCount,
          latest.round   AS latestRound
        FROM class_session s
        LEFT JOIN class_history ch
          ON s.class_id = ch.class_id
        LEFT JOIN (
          SELECT class_id, round
          FROM (
            SELECT
              class_id,
              round,
              ROW_NUMBER() OVER (
                PARTITION BY class_id
                ORDER BY round_first DESC, round_second DESC
              ) AS rn
            FROM class_history
            WHERE class_id IN (:classIds)
          ) t
          WHERE t.rn = 1
        ) AS latest
          ON latest.class_id = s.class_id
        WHERE s.class_id IN (:classIds)
        GROUP BY s.class_id, latest.round
        """, nativeQuery = true)
    List<SessionBalanceProjection> findSessionAndHistoryCounts(@Param("classIds") List<Long> classIds);

    Optional<Session> findByClassEntityAndDeletedAtIsNull(ClassEntity classEntity);

}

