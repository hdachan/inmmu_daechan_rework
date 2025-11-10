package inmuu.membermanagement.controller.api.instructor;

import inmuu.membermanagement.controller.api.instructor.dto.PayCountDTO;
import inmuu.membermanagement.dto.PageResponseDTO;
import inmuu.membermanagement.dto.UserAttendListDTO;
import inmuu.membermanagement.service.ClassService;
import inmuu.membermanagement.service.CustomUserDetails;
import inmuu.membermanagement.service.StaffService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;


@Slf4j
@RequestMapping("/api/instructor")
@RestController
@RequiredArgsConstructor
public class UserAttendListApiController {

    private final ClassService classService;
    private final StaffService staffService;

    /**
     * [강사의 출석부 리스트를 조회한다]
     *
     * @param userDetails
     * @param searchTerm
     * @param month
     * @param pageable
     * @return
     */
    @GetMapping("/userAttendList")
    public ResponseEntity<PageResponseDTO<UserAttendListDTO>> getClassesByInstructor(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate month,
            @PageableDefault(size = 10, sort = "startAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        // 현재 로그인한 강사의 staffId 가져오기
        Long staffId = userDetails.getStaffId();
        if (staffId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        log.info("✅ 출석부 조회 요청 - staffId: {}", staffId) ;
        log.info("✅ 출석부 조회 요청 - month: {}", month) ;

        // ✅ 서비스에서 강사의 출석부 데이터 조회
        Page<UserAttendListDTO> userAttendListPage = classService.userAttendListPage(searchTerm, month ,staffId, pageable);

        // ✅ DTO 변환하여 페이징 응답 반환
        PageResponseDTO<UserAttendListDTO> responseDTO = new PageResponseDTO<>(
                userAttendListPage.getContent(),
                userAttendListPage.getTotalPages(),
                userAttendListPage.getTotalElements(),
                userAttendListPage.getNumber(),
                userAttendListPage.getSize()
        );

        return ResponseEntity.ok(responseDTO);
    }

    /**
     * [ 강사의 모든 당월 시수유형을 집계하여 토탈을 냄  ]
     *
     * @param userDetails
     *
     * @return payCountDTO
     */

    @GetMapping("/pay-count")
    public ResponseEntity<PayCountDTO> getPayCount(@AuthenticationPrincipal CustomUserDetails userDetails){

        // ✅ 현재 로그인한 강사의 staffId 가져오기
        Long staffId = userDetails.getStaffId();

        if (staffId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

       PayCountDTO payCountDTO =  staffService.getInstructorPayCount(staffId);

        return ResponseEntity.ok(payCountDTO);
    }




}
