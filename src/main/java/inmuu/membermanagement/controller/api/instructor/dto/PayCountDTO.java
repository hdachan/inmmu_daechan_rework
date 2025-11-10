package inmuu.membermanagement.controller.api.instructor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Schema(description = "강사로그인 시수 카운트 DTO")
public class PayCountDTO {

    private Long staffId;
    private Long needPayOrPaidCount;
    private Long dropCount;
    private Long holdingCount;
    private Long oneHourCount;
    private Long thirtyMinCount;
    private Long recording;
    private Long uni;
    private Long theory;
    private Long incentive1;
    private Long incentive2;
    private Long incentive3;
    private Long incentive4;
}
