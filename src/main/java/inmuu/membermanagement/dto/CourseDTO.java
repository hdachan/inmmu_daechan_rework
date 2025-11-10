package inmuu.membermanagement.dto;

import inmuu.membermanagement.enums.CourseEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "과목을 조회하는 DTO")
public class CourseDTO {

    private Long courseId;
    private CourseEnum courseName;

}
