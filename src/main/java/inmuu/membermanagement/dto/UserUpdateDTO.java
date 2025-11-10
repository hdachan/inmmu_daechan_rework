package inmuu.membermanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Schema(description = "유저 기본 정보 수정 DTO")
@Getter
@Setter
@AllArgsConstructor
public class UserUpdateDTO {

    private String username;
    private String phone;
    private String secondPhone;
    private Long trialStaffId;
    private String trialMemo;
    private LocalDate trialAt;

}
