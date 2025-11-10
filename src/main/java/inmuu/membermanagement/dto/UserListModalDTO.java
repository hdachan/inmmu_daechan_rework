package inmuu.membermanagement.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;


@Schema(description = "유저 기본 정보 수정 조회 DTO")
@Getter
@AllArgsConstructor
public class UserListModalDTO {
    private String username;
    private String phone;
    private String secondPhone;
    private Long trialStaffId;
    private String trialMemo;
    private LocalDate trialAt;
}
