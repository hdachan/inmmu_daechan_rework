package inmuu.membermanagement.controller.api.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WeeklyReservationDTO { // 주간 예약 목록 조회

    private Long reservationId;
    private Long staffId;

    private String reserverName;
    private String reservedDate; // yyyy-MM-dd
    private String startTime;    // "10:30"
    private Long roomId;
}
