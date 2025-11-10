package inmuu.membermanagement.controller.web.management.staffs.dto;

import inmuu.membermanagement.enums.BankNameEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Schema(description = "강사 월말결산 페이지 조회 DTO")
public class InstructorManageListDTO {

    private Long branchId;
    private Long staffId;
    private String staffName;
    private BankNameEnum bankName;
    private String accountNumber;
    private String loginId;
    private Integer baseRate;
    private Integer extraPay;

    private Long needPayOrPaidCount;
    private Long dropCount;
    private Long holdingCount;
    private Long oneHourCount;
    private Long thirtyMinCount;
    private Long recording;
    private Long uni;
    private Long theory;
    private Long oneDay;

    private Long regTrialLessonCount;
    private Long notRegTrialLessonCount;
    private Long incentive1;
    private Long incentive2;
    private Long incentive3;
    private Long incentive4;

}


