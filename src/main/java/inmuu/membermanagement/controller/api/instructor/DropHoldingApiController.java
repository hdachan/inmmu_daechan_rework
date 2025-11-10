package inmuu.membermanagement.controller.api.instructor;

import inmuu.membermanagement.controller.api.instructor.dto.DropHoldingListDTO;
import inmuu.membermanagement.service.ClassService;
import inmuu.membermanagement.service.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *
 *
 */

@Slf4j
@RequestMapping("/api/instructor")
@RestController
@RequiredArgsConstructor
public class DropHoldingApiController {

    private final ClassService classService;


    //수강종료, 홀딩 조회
    @GetMapping("/showDropAndHolding")
    public ResponseEntity<DropHoldingListDTO> showDropAndHoldingList(@AuthenticationPrincipal CustomUserDetails userDetails) {

        // 1. 로그인 여부 체크
        if (userDetails == null || userDetails.getStaffId() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        Long staffId = userDetails.getStaffId();
        DropHoldingListDTO response = classService.getDropAndHolding(staffId);

        // 2. 데이터가 없으면 `204 No Content` 반환
        if (response.getClasses().isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(response);
    }

}
