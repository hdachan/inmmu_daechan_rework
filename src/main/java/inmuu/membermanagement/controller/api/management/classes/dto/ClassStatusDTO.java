package inmuu.membermanagement.controller.api.management.classes.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "클래스 상태 DTO")
public class ClassStatusDTO {

    private Long NEEDPAYMENT;
    private Long PAID;
    private Long DROP;
    private Long HOLDING;

}
