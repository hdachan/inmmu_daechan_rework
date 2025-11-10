package inmuu.membermanagement.controller.api.management.staffs.dto;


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
@Schema(description = "은행 정보 업데이트 DTO")
public class BankInfoDTO {

    private BankNameEnum bankName;
    private String accountNumber;
}
