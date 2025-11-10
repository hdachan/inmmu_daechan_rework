package inmuu.membermanagement.controller.api.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class TodayReservationDTO {

    private Long reservationId;
    private Long roomId;
    private String floor;
    private String purpose;
    private String roomName;
    private String staffName;
    private Long staffId;
    private LocalTime startTime;
    private LocalTime endTime;
}
