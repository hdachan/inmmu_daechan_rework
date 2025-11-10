package inmuu.membermanagement.controller.api.management.classes.dto;

import inmuu.membermanagement.enums.PayMethodNameEnum;
import inmuu.membermanagement.enums.PayRefundDetailEnum;
import inmuu.membermanagement.enums.PayStatusNameEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PayHistoryDTO {
    private int count;
    private LocalDate payDate;
    private PayStatusNameEnum payStatus;
    private PayMethodNameEnum payMethod;
    private PayRefundDetailEnum payRefundDetail;
}
