package inmuu.membermanagement.controller.api.management.classes.dto;

import inmuu.membermanagement.enums.ClassStatusEnum;
import inmuu.membermanagement.enums.CourseEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@Schema(description = "모든 클래스를 조회하는 DTO")
public class ClassListDTO {
    private Long classId;
    private String username;
    private String phone;
    private CourseEnum courseName;
    private String staffName;
    private LocalDate startAt;
    private LocalDate dropAt;
    private ClassStatusEnum classStatus;
    private int sessionBalance;
    private long totalClassCount;
    private String classDuration;
    private String classMemo;
    private String latestRound;
}

