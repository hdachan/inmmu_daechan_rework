package inmuu.membermanagement.controller.api.management.classes;

import inmuu.membermanagement.controller.api.management.classes.dto.ClassListDTO;
import inmuu.membermanagement.controller.api.management.classes.dto.ClassStatusDTO;
import inmuu.membermanagement.dto.CourseDTO;
import inmuu.membermanagement.dto.PageResponseDTO;
import inmuu.membermanagement.dto.StaffDTO;
import inmuu.membermanagement.dto.UserProfileDTO;
import inmuu.membermanagement.enums.ClassDurationEnum;
import inmuu.membermanagement.enums.ClassStatusEnum;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@Slf4j
@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class ClassLoadController {

    private final ClassService classService;
    private final StaffService staffService;

    /**
     * [수강생 클래스 목록을 페이징 조회하는 API]
     *
     * 설명:
     * - 로그인한 사용자의 소속 지점(branchId)을 기준으로
     *   수강생의 클래스 정보를 조건별로 필터링하여 페이징 조회함
     *
     * 필터 조건:
     * - searchTerm         : 수강생 이름 또는 전화번호 일부 검색
     * - courseId           : 특정 과정을 기준으로 필터링
     * - staffId            : 담당 강사로 필터링
     * - classStatus        : 클래스 상태 (ACTIVE, DROP 등)
     * - classDuration      : 수업 기간 (REGULAR, RECORDING 등)
     * - month              : 수업 시작일 기준으로 특정 월 조회
     * - pageable           : 페이징 및 정렬 조건
     *
     * 권한 조건:
     * - 로그인 필수 (userDetails)
     * - 소속 지점(branchId)에 따라 조회 범위 제한
     *
     * @param searchTerm 검색어 (이름 또는 전화번호 일부)
     * @param courseId 과정 ID
     * @param staffId 강사 ID
     * @param classStatus 클래스 상태
     * @param classDuration 수업 기간
     * @param month 조회 기준 월 (startAt 기준)
     * @param pageable 페이징 조건
     * @param userDetails 로그인 사용자 정보
     * @return 페이징된 ClassListDTO 목록
     */

    @GetMapping("/classList")
    public ResponseEntity<PageResponseDTO<ClassListDTO>> getClasses(
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) Long courseId,
            @RequestParam(required = false) Long staffId,
            @RequestParam(required = false) ClassStatusEnum classStatus,
            @RequestParam(required = false) ClassDurationEnum classDuration,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate month,
            @PageableDefault(size = 50, sort = "startAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal CustomUserDetails userDetails
            ) {

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        UserProfileDTO dto = new UserProfileDTO(
                userDetails.getUsername(),
                userDetails.getStaffId(),
                userDetails.getBranchId(),
                userDetails.getAuthorities().toString()
        );

        Long branchId = dto.getBranchId();
        log.info("classList Api controller 호출");
        Page<ClassListDTO> classPage = classService.getClassList(branchId, searchTerm, courseId, staffId, classStatus, classDuration, month, pageable);

        PageResponseDTO<ClassListDTO> responseDTO = new PageResponseDTO<>(
                classPage.getContent(),
                classPage.getTotalPages(),
                classPage.getTotalElements(),
                classPage.getNumber(),
                classPage.getSize()
        );

        return ResponseEntity.ok(responseDTO);
    }

    /**
     * [과목과 강사님을 필터링 할 수 있게 제공]
     * @param userDetails
     * @return 200 ok
     */
    @GetMapping("/classFilters")
    public ResponseEntity<Map<String, Object>> getClassFilters(@AuthenticationPrincipal CustomUserDetails userDetails
    ) {

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        UserProfileDTO dto = new UserProfileDTO(
                userDetails.getUsername(),
                userDetails.getStaffId(),
                userDetails.getBranchId(),
                userDetails.getAuthorities().toString()
        );

        Long branchId = dto.getBranchId();

        List<CourseDTO> courseList = staffService.getAllCourses();
        List<StaffDTO> staffList = staffService.getStaffByBranch(branchId);

        Map<String, Object> response = new HashMap<>();
        response.put("courseList", courseList);
        response.put("staffList", staffList);

        log.info(response.toString());
        return ResponseEntity.ok(response);
    }

    /**
     * [상태별 인원 집계]
     *
     * @param userDetails
     * @return 각 상태별로 집계된 인원수 카운트
     */
    @GetMapping("/status")
    public ResponseEntity<ClassStatusDTO> getClassStatusCounts(@AuthenticationPrincipal CustomUserDetails userDetails){

        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        UserProfileDTO dto = new UserProfileDTO(
                userDetails.getUsername(),
                userDetails.getStaffId(),
                userDetails.getBranchId(),
                userDetails.getAuthorities().toString()
        );

        Long branchId = dto.getBranchId();


        ClassStatusDTO classStatusDTO = classService.getClassStatusCount(branchId);

        return ResponseEntity.ok(classStatusDTO);
    }

}
