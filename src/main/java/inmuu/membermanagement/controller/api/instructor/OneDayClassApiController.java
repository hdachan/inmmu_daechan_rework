package inmuu.membermanagement.controller.api.instructor;

import inmuu.membermanagement.controller.api.instructor.dto.OneDayClassListDTO;
import inmuu.membermanagement.dto.TrialListDTO;
import inmuu.membermanagement.service.ClassService;
import inmuu.membermanagement.service.CustomUserDetails;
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
public class OneDayClassApiController {

    private final ClassService classService;


    /**
     * [월별 원데이 수업을 조회한다]
     *
     * @param userDetails
     * @param year
     * @param month
     * @return
     */
    @GetMapping("/oneDayClass")
    public ResponseEntity<List<OneDayClassListDTO>> getOneDayClassByMonthAjax(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam int year,
            @RequestParam int month
    ) {
        Long staffId = userDetails.getStaffId();

        if (staffId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        List<OneDayClassListDTO> onedayClass =
                classService.getOneDayClassForMonth(staffId, year, month);

        return ResponseEntity.ok(onedayClass);
    }
}
