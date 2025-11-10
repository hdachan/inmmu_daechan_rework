package inmuu.membermanagement.controller.common;

import inmuu.membermanagement.service.InstructorMonthlyReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ReportTestController {

    private final InstructorMonthlyReportService reportService;

    @GetMapping("/admin/test/monthly-report")
    public String triggerReportGeneration() {
        reportService.generateMonthlyReport();
        return "강사 월간 리포트 생성 완료!";
    }
}
