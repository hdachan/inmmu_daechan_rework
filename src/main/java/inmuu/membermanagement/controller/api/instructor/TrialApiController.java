package inmuu.membermanagement.controller.api.instructor;

import inmuu.membermanagement.dto.TrialListDTO;
import inmuu.membermanagement.service.CustomUserDetails;
import inmuu.membermanagement.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RequestMapping("/api/instructor")
@RestController
@RequiredArgsConstructor
public class TrialApiController {

    private final UserService userService;

    /**[ 강사가 월별 체험레슨 내역을 조회한다 ]
     *
     * @param userDetails
     * @param year
     * @param month
     * @return
     */
    @GetMapping("/trialUsers")
    public ResponseEntity<List<TrialListDTO>> getTrialUsersByMonthAjax(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam int year,
            @RequestParam int month
    ) {

        Long staffId = userDetails.getStaffId();
        if (staffId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<TrialListDTO> trialUsers = userService.getTrialListForMonth(staffId, year, month);

        log.info(trialUsers.toString());

        return ResponseEntity.ok(trialUsers);
    }
}
