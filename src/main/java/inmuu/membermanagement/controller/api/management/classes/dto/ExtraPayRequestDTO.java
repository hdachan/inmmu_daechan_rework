package inmuu.membermanagement.controller.api.management.classes.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.YearMonth;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExtraPayRequestDTO {

    @NotNull
    private Long branchId;

    @NotNull
    private Long staffId;

    @NotBlank
    private String staffName;  // 추가된 필드

    @NotBlank
    private String loginId;    // 기존에 쓰던 필드

    /** yyyy-MM 형식 */
    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM")
    private YearMonth yearMonth;

    @Min(0)
    private int extraPay;

}
