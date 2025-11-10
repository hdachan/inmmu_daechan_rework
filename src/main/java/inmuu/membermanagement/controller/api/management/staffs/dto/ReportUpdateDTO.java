package inmuu.membermanagement.controller.api.management.staffs.dto;


import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Schema(description = "강사 월말결산 업데이트 DTO")
public class ReportUpdateDTO {


    private Long branchId;
    private Long staffId;
    private String staffName;
    private String loginId;

    private Integer reportYear;
    private Integer reportMonth;

    private Long needPayOrPaidCount;
    private Long dropCount;
    private Long holdingCount;
    private Long oneHourCount;
    private Long thirtyMinCount;
    private Long recording;
    private Long uni;
    private Long regTrialLessonCount;
    private Long notRegTrialLessonCount;
    private Long incentive1;
    private Long incentive2;
    private Long incentive3;
    private Long incentive4;

}
