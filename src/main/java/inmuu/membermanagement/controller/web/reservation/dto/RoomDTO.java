package inmuu.membermanagement.controller.web.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RoomDTO {
    private Long roomId;
    private String roomName;
    private String floor;
    private String purpose;
    private String roomDetail;
}
