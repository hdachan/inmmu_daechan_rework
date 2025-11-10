package inmuu.membermanagement.controller.api.instructor.dto;

import inmuu.membermanagement.enums.ClassStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
@Schema(description = "DROPHOLDINGLIST를 위한 DTO")
public class DropHoldingDTO {

    private String username;
    private ClassStatusEnum status;
    private LocalDate joinAt;
    private LocalDate dropAt;
    private int sessionBalance;
    private String round;
    private String classMemo;
}
