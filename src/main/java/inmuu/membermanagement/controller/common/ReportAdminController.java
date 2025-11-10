package inmuu.membermanagement.controller.common;

import inmuu.membermanagement.service.InstructorMonthlyReportService;
import io.swagger.v3.oas.annotations.Operation;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 운영 중 필요에 따라 과거 월 리포트를 재생성(upsert)할 수 있는 관리용 API
 */
@RestController
@RequestMapping("/admin/report")
@RequiredArgsConstructor
@Slf4j
public class ReportAdminController {

    private final InstructorMonthlyReportService reportService;

    //http://localhost:8080/admin/report/backfill?year=2025&month=7
    @Operation(summary = "월별 리포트 백필",
            description = "year, month 파라미터로 지정된 월의 강사 리포트를 upsert 합니다.")
    @PreAuthorize("hasRole('HEADOFFICE')")  // 관리자 권한으로만 호출 가능
    @RequestMapping(
            path = "/backfill",
            method = { RequestMethod.POST, RequestMethod.GET }
    )
    public ResponseEntity<?> backfill(
            @RequestParam int year,
            @RequestParam int month
    ) {
        log.info("🔄 백필 실행 요청: {}년 {}월", year, month);
        reportService.generateMonthlyReportFor(year, month);
        log.info("✅ 백필 완료: {}년 {}월", year, month);
        return ResponseEntity
                .ok()
                .body(String.format("Backfilled reports for %d-%02d", year, month));
    }
}

