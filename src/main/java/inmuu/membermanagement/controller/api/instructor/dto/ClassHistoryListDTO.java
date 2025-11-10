package inmuu.membermanagement.controller.api.instructor.dto;

import inmuu.membermanagement.enums.AttendanceStatusEnum;
import inmuu.membermanagement.enums.ClassDurationEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@AllArgsConstructor
@Getter
@Schema(description = "강사가 수업 히스토리를 조회할때의 DTO")
public class ClassHistoryListDTO {

    private Long classHistoryId;
    private AttendanceStatusEnum attendanceStatus;
    private LocalDate attendedAt;
    private ClassDurationEnum classDutation;
    private String round;

}
