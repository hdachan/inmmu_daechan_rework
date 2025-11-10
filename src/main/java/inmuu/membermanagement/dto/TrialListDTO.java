package inmuu.membermanagement.dto;

import inmuu.membermanagement.enums.RegStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class TrialListDTO {

    private Long userId;
    private String username;
    private RegStatusEnum regStatus;
    private LocalDate joinAt;

}
