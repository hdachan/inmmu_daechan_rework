package inmuu.membermanagement.controller.web.management.classes.dto;

import inmuu.membermanagement.enums.CourseEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "세션 추가 폼에 사용자 정보를 불러오는 DTO")
public class SessionFormDTO {

    private Long classId;
    private String username;
    private CourseEnum courseName;
    private String staffName;


}
