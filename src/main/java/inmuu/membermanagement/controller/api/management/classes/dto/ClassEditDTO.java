package inmuu.membermanagement.controller.api.management.classes.dto;


import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import inmuu.membermanagement.enums.ClassDurationEnum;
import inmuu.membermanagement.enums.ClassStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "클래스 정보를 조회, 수정하는 DTO")
public class ClassEditDTO {

    private  Long classId;

    @JsonSetter(nulls = Nulls.SKIP)
    private ClassStatusEnum classStatus;

    private String classMemo;
    private Long courseId;
    private ClassDurationEnum classDuration;

    // ✅ JPQL에서 사용할 생성자 추가
    public ClassEditDTO(Long classId, String classMemo, ClassStatusEnum classStatus, Long courseId, ClassDurationEnum classDuration) {

        this.classId = classId;
        this.classMemo = classMemo;
        this.classStatus = classStatus;
        this.courseId = courseId;
        this.classDuration = classDuration;

    }
}
