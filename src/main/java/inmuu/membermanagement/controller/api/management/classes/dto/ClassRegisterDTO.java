package inmuu.membermanagement.controller.api.management.classes.dto;

import inmuu.membermanagement.enums.ClassDurationEnum;
import inmuu.membermanagement.enums.CourseEnum;
import inmuu.membermanagement.enums.PayMethodNameEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "클래스 클래스 등록폼 DTO")
public class ClassRegisterDTO {

    private Long userId;
    //private Long courseId;
    private CourseEnum courseName;
    private Long staffId;
    private Long branchId;

    private ClassDurationEnum classDuration;

    private PayMethodNameEnum payMethod;

}
