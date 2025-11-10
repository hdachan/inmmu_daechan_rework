package inmuu.membermanagement.controller.api.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TodayReservationRequestDTO {

    private Long roomId;
    private String guestName;
    private String startTime;
    private LocalDate reservedDate;

}
