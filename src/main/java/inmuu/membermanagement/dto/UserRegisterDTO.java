package inmuu.membermanagement.dto;


import inmuu.membermanagement.enums.CourseEnum;
import inmuu.membermanagement.enums.PayMethodNameEnum;
import inmuu.membermanagement.enums.UserReferEnum;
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
public class UserRegisterDTO {

    @NotNull(message = "지점 정보가 누락되었습니다.")
    private Long branchId;  // ✅ 지점 ID (서비스에서 Branch 객체로 변환)

    @NotBlank(message = "이름은 필수 입력 사항입니다.")
    @Size(min = 2, max = 50, message = "이름은 최소 2자 이상, 최대 50자 이하여야 합니다.")
    private String username;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @NotNull(message = "생년월일은 필수 입력 사항입니다.")
    private LocalDate birth;

    @NotBlank(message = "전화번호는 필수 입력 사항입니다.")
    @Pattern(
            regexp = "^01[0-9]{8,9}$",
            message = "핸드폰번호는 01로 시작하는 10자리 또는 11자리 숫자여야 합니다."
    )
    private String phone;

    //@Pattern(regexp = "^010[0-9]{8}$", message = "로그인 ID는 010으로 시작하는 11자리 숫자여야 합니다.")
    private String secondPhone;

    @NotBlank(message = "지역(시)은 필수 입력 사항입니다.")
    private String location;

    @NotBlank(message = "지역(동)은 필수 입력 사항입니다.")
    private String locationDetail;

    @NotNull(message = "유입경로를 선택해 주세요.")
    private UserReferEnum userRefer;

    private String userReferDetail;

    private Long trialStaff;

    private String trialMemo;

    private CourseEnum trialCourse;

    //OnedayClass
    private PayMethodNameEnum payMethod;

    private Long oneDayStaff;

}