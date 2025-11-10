package inmuu.membermanagement.repository;

import inmuu.membermanagement.dto.CourseDTO;
import inmuu.membermanagement.entity.Course;
import inmuu.membermanagement.enums.CourseEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    @Query("SELECT new inmuu.membermanagement.dto.CourseDTO(c.courseId, c.courseName) FROM Course c")
    List<CourseDTO> findAllCoursesAsDTO();

    Optional<Course> findByCourseName(CourseEnum courseName);
}
