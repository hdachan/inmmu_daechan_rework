package inmuu.membermanagement.controller.api.reservation.dto;


import lombok.*;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class RoomReservationRequestDTO {
    private Long roomId;
    private List<ReservationSlot> reservations;

    @Data
    public static class ReservationSlot {
        private LocalDate reservedDate;
        private String startTime; // "10:30" 형식
    }
}

