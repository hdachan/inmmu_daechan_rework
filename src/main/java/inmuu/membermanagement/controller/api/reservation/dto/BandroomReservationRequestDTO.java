package inmuu.membermanagement.controller.api.reservation.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class BandroomReservationRequestDTO {

    private Long roomId;
    private LocalDate reservedDate;

    private String startTime; // "13:30"

    private int durationMinutes; // 30, 60, 90, 120 중 선택

    @NotBlank(message = "이름은 필수입니다.")
    @Size(max = 15, message = "이름은 최대 15자까지 가능합니다.")
    private String guestName;

    @NotBlank(message = "예약 비밀번호는 필수입니다.")
    @Pattern(regexp = "^\\d{5}$", message = "예약 비밀번호는 숫자 5자리여야 합니다.")
    private String reservationPassword; // 5자리 숫자 문자열

}
