package inmuu.membermanagement.dto;

import inmuu.membermanagement.enums.StaffRoleEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Getter
@Setter
public class StaffRegisterDTO {

    @NotBlank(message = "이름은 필수 입력 사항입니다.")
    @Size(min = 2, max = 50, message = "이름은 최소 2자 이상, 최대 50자 이하여야 합니다.")
    @Pattern(regexp = "^[a-zA-Z가-힣0-9]+$", message = "이름에는 특수문자를 포함할 수 없습니다.")
    private String staffName;

    @NotBlank(message = "로그인 ID는 필수 입력 사항입니다.")
    @Pattern(regexp = "^[a-zA-Z0-9._-]{4,20}$",
            message = "아이디는 영문·숫자·._- 조합 4~20자 이내여야 합니다.")
    private String loginId;

    @NotBlank(message = "핸드폰 번호는 필수 입력 사항입니다.")
    @Pattern(regexp = "^010[0-9]{8}$", message = "핸드폰번호는 010으로 시작하는 11자리 숫자여야 합니다.")
    @Size(min = 11, max = 11, message = "")
    private String phone;

    @NotNull(message = "생년월일은 필수 입력 사항입니다.")
    @DateTimeFormat(pattern = "yyyy-MM-dd") // 🔥 날짜 형식 변환
    private LocalDate staffBirth; // 🔥 Thymeleaf와 매핑될 변수명

    @NotBlank(message = "비밀번호는 필수 입력 사항입니다.")
    @Size(min = 6, message = "비밀번호는 최소 6자 이상이어야 합니다.")
    private String password;

    @NotNull(message = "지점 선택은 필수입니다.")
    private Long branchId;

    @NotNull(message = "과목 선택은 필수입니다.")
    private Long courseId;

}
