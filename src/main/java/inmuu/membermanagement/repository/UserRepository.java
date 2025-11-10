package inmuu.membermanagement.repository;

import inmuu.membermanagement.dto.TrialListDTO;
import inmuu.membermanagement.entity.User;
import inmuu.membermanagement.projection.UserListProjection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {


    @Query("""
    SELECT u.userId AS userId, 
           u.username AS username, 
           u.phone AS phone, 
           u.secondPhone AS secondPhone,
           u.regStatus AS regStatus, 
           c.courseName AS trialCourseName,
           s.staffName AS trialStaffName, 
           u.joinAt AS joinAt,
           u.aligo AS aligo, 
           u.isTexted AS isTexted, 
           u.userRefer AS userRefer,
           u.userReferDetail AS userReferDetail,
           u.trialMemo AS trialMemo
    FROM User u
    LEFT JOIN u.trialCourse c
    LEFT JOIN u.trialStaff s
    WHERE u.branch.branchId = :branchId
    AND (:searchTerm IS NULL OR u.username LIKE CONCAT('%', :searchTerm, '%') OR u.phone LIKE CONCAT('%', :searchTerm, '%')) 
    AND (:courseId IS NULL OR c.courseId = :courseId OR c.courseId IS NULL)
    AND (:staffId IS NULL OR s.staffId = :staffId OR s.staffId IS NULL)
    ORDER BY u.joinAt DESC, u.userId DESC
""")
    Page<UserListProjection> findFilteredUsers(
            @Param("branchId") Long branchId,
            @Param("searchTerm") String searchTerm,
            @Param("courseId") Long courseId,
            @Param("staffId") Long staffId,
            Pageable pageable
    );


    @Query("""
        SELECT new inmuu.membermanagement.dto.TrialListDTO(
            u.userId,
            u.username,
            u.regStatus,
            u.joinAt
        )
        FROM User u
        WHERE u.trialStaff.staffId = :staffId
        AND YEAR(u.joinAt) = :year
        AND MONTH(u.joinAt) = :month
        AND u.trialCourse.courseId != 11
        ORDER BY u.joinAt DESC
        """)
            List<TrialListDTO> findTrialUsersByStaffAndMonth(
                    @Param("staffId") Long staffId,
                    @Param("year") int year,
                    @Param("month") int month
    );

    boolean existsByPhone(String phone);


    @Query("SELECT u FROM User u WHERE u.userId = :userId")
    Optional<User> findUserEvenIfDeleted(@Param("userId") Long userId);

}
