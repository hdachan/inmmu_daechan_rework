package inmuu.membermanagement.controller.api.instructor.dto;

import inmuu.membermanagement.enums.AttendanceStatusEnum;
import inmuu.membermanagement.enums.ClassStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "출석 처리 DTO")
public class AttendanceRequestDTO {

    private Long classId;
    private ClassStatusEnum classStatus;
    private AttendanceStatusEnum status;
    private String round;
    private LocalDate attendanceAt;

}
