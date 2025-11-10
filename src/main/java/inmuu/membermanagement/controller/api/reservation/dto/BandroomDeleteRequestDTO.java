package inmuu.membermanagement.controller.api.reservation.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BandroomDeleteRequestDTO {
    private Long reservationId;
    private String password;
}
