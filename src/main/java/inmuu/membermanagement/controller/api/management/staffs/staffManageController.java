package inmuu.membermanagement.controller.api.management.staffs;

import inmuu.membermanagement.controller.api.management.classes.dto.ExtraPayRequestDTO;
import inmuu.membermanagement.controller.api.management.staffs.dto.BankInfoDTO;
import inmuu.membermanagement.controller.api.management.staffs.dto.ReportUpdateDTO;
import inmuu.membermanagement.controller.web.management.staffs.dto.InstructorManageListDTO;
import inmuu.membermanagement.service.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.YearMonth;
import java.util.List;
import java.util.Map;

/**
 *
 * [ 운영자의 강사 관리 페이지의 API]
 *
 */

@RestController
@Slf4j
@RequestMapping("/api/manageInstructor")
@RequiredArgsConstructor
public class staffManageController {

    private final StaffService staffService;
    private final ReportService reportService;
    private final BaseRateService baseRateService;
    private final InstructorMonthlyReportService instructorMonthlyReportService;

    /**
     * [ 강사의 로그인 비밀번호를 재설정하는 API ]
     *
     * 조건: ROLE_INSTRUCTOR의 비밀번호만 변경이 가능함
     *
     * 설명: 검증을 하지않고 비밀번호를 초기화 함
     * @param staffId
     * @param newPassword
     * @param adminUser
     * @return
     */
    @PostMapping("/{staffId}/reset-password")
    @ResponseBody
    public ResponseEntity<String> resetPasswordByAdmin(@PathVariable Long staffId,
                                                       @RequestParam String newPassword,
                                                       @AuthenticationPrincipal CustomUserDetails adminUser
                                                       ) {
        //운영자 또는 본사팀인지 확인

        if (!adminUser.isHeadoffice() && !adminUser.isBranchManager()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("접근 권한이 없습니다.");
        }

        log.info("staffId: " + staffId);

        staffService.resetPasswordByAdmin(staffId, newPassword);
        return ResponseEntity.ok("비밀번호가 초기화되었습니다.");

    }

    @DeleteMapping("/{staffId}/delete")
    public ResponseEntity<Map<String, String>> deleteClass(@PathVariable Long staffId) {

        try {
            staffService.deleteStaff(staffId);
            return ResponseEntity.ok(Map.of("message", "강사가 정상적으로 삭제되었습니다."));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        }
    }


    @PostMapping("/extra-pay")
    public ResponseEntity<?> saveExtraPay(
            @Valid @RequestBody ExtraPayRequestDTO req

    ) {
        // 파라미터 없으면 당월, 있으면 해당 연월
        reportService.saveExtraPay(
                req.getBranchId(),
                req.getStaffId(),
                req.getYearMonth().getYear(),
                req.getYearMonth().getMonthValue(),
                req.getExtraPay(),
                req.getLoginId(),
                req.getStaffName()    // DTO로 받은 staffName 전달
        );
        return ResponseEntity.ok(Map.of("message", "기타급여가 저장되었습니다."));
    }

    @PatchMapping("/{staffId}/base-rate")
    public ResponseEntity<Map<String, String>> updateBaseRate(
            @PathVariable Long staffId,
            @RequestParam @Min(0) Integer baseRate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM") YearMonth yearMonth
    ) {
        baseRateService.updateBaseRate(staffId, yearMonth, baseRate);
        return ResponseEntity.ok(Map.of("message", "기본 시급이 저장되었습니다."));
    }

    @PostMapping("/counts")
    public ResponseEntity<Map<String, String>> updateCounts (@RequestBody ReportUpdateDTO dto){

        log.info("counts DTO");
        log.info(dto.toString());

        reportService.updateCounts(dto);
        return ResponseEntity.ok(Map.of("message", "시수가 수정되었습니다."));
    }

    @PostMapping("/{staffId}/updateBankInfo")
    public ResponseEntity<?> updateBankInfo(
            @PathVariable Long staffId,
            @RequestBody BankInfoDTO dto

            ){
        try {
            staffService.updateBankInfo(staffId, dto.getBankName(), dto.getAccountNumber());
            return ResponseEntity.ok().body(Map.of("message", "은행 정보가 업데이트되었습니다."));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "해당 강사를 찾을 수 없습니다."));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "서버 오류가 발생했습니다."));
        }
    }


    @GetMapping("/downloadExcel")
    public List<InstructorManageListDTO> downloadExcelData(
            @RequestParam("yearMonth") @DateTimeFormat(pattern = "yyyy-MM") YearMonth yearMonth,
            @RequestParam(value = "staffName", required = false) String staffName,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "로그인 필요");
        }

        Long branchId = userDetails.getBranchId();

        return instructorMonthlyReportService
                .getInstructorMonthlyReportNoPaging(branchId, staffName, yearMonth);
    }

}