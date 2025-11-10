package inmuu.membermanagement.controller.api.instructor;

import inmuu.membermanagement.controller.api.instructor.dto.AttendanceRequestDTO;
import inmuu.membermanagement.enums.StaffRoleEnum;
import inmuu.membermanagement.service.AttendanceService;
import inmuu.membermanagement.service.ClassHistoryService;
import inmuu.membermanagement.service.CustomUserDetails;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * [ 강사의 출석과 출석취소 API 컨트롤러]
 */
@Slf4j
@RequestMapping("/api/instructor")
@RestController
@RequiredArgsConstructor
public class AttendanceApiController {

    public final ClassHistoryService classHistoryService;
    public final AttendanceService attendanceService;

    /**
     * [강사가 출석처리를 한다]
     *
     * @param requestDTO AttendanceRequestDTO{classId, classStatus, status, round, attendanceAt}
     * @param userDetails 로그인 검증
     * @return 성공시 200 ok 실패시 400
     */

    @PostMapping("/markAttendance")
    public ResponseEntity<Map<String, Object>> updateAttendanceState (@RequestBody AttendanceRequestDTO requestDTO,
                                                                      @AuthenticationPrincipal UserDetails userDetails){

        log.info(requestDTO.getClassId() + "출석처리 컨트롤러");
        Map<String, Object> response = new HashMap<>();


        // 로그인한 사용자 정보 확인 (Spring Security 세션 기반)
        if (userDetails == null) {
            response.put("success", false);
            response.put("message", "🚨 로그인 후 이용해주세요.");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        try {
            attendanceService.MarkAttendance(requestDTO);

            response.put("success", true);
            response.put("message", "✅ 출석이 정상적으로 처리되었습니다.");

            return ResponseEntity.ok(response);

        } catch (EntityNotFoundException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } catch (IllegalArgumentException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "🚨 서버 오류 발생: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }

    }

    /**
     * [가장 최근 회차의 출석을 취소한다]
     *
     * - 조건: ROLE_INSTRUCTOR- 당월출석만 취소 가능
     *        관리자 권한 - 당월이 아닌 출석도 취소 가능함
     *
     * @param userDetails
     * @param classId - classId로 classHistory를 조회하여 가장 최근 회차를 취소한다.
     *
     * @return 성공시  200 ok 실패시 500 에러
     */

    //가장 최근 출석 취소
    @DeleteMapping("/cancel-latest")
    public ResponseEntity<?> cancelLatestAttendance(@AuthenticationPrincipal CustomUserDetails userDetails, @RequestParam Long classId) {
        try {
            StaffRoleEnum role = userDetails.getStaffRoleEnum();
            classHistoryService.cancelLatestAttendance(classId,role);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "출석이 취소되었습니다."
            ));
        } catch (IllegalArgumentException | EntityNotFoundException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "success", false,
                    "message", "서버 오류 발생: " + e.getMessage()
            ));
        }
    }


}
