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
@Schema(description = "월별 급여 합계 DTO")
public class SalaryTotalSummaryDTO {

    private Long totalSalary; // 세전 급여 총합
    private Long totalTax;    // 세금 합계
    private Long totalNet;    // 실지급 합계

    private Long totalNeedPayOrPaidCount;
    private Long totalDropCount;
    private Long totalHoldingCount;
}
