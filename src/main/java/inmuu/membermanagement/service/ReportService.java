package inmuu.membermanagement.service;

import inmuu.membermanagement.controller.api.management.staffs.dto.ReportUpdateDTO;
import inmuu.membermanagement.controller.api.management.staffs.dto.SalaryTotalSummaryDTO;
import inmuu.membermanagement.entity.InstructorMonthlyReport;
import inmuu.membermanagement.repository.InstructorMonthlyReportRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.YearMonth;

@AllArgsConstructor
@Service
public class ReportService {

    private final InstructorMonthlyReportRepository reportRepository;

    @Transactional
    public void saveExtraPay(
            Long branchId, Long staffId,
            int year, int month, int extraPay, String loginId, String staffName
    ) {
        reportRepository.upsertExtraPay(branchId ,staffId, year, month, extraPay, loginId, staffName);
    }


    @Transactional
    public void updateCounts(ReportUpdateDTO dto) {

        InstructorMonthlyReport report = reportRepository
                .findByStaffIdAndBranchIdAndLoginIdAndReportYearAndReportMonth(
                        dto.getStaffId(),
                        dto.getBranchId(),
                        dto.getLoginId(),
                        dto.getReportYear(),
                        dto.getReportMonth()
                )
                .orElseThrow(() -> new EntityNotFoundException(
                        "해당 월 리포트가 없습니다: staffId=" + dto.getStaffId()
                                + ", year=" + dto.getReportYear()
                                + ", month=" + dto.getReportMonth())
                );

        // DTO 로부터 넘어온 필드만 업데이트
        report.setOneHourCount(dto.getOneHourCount());
        report.setThirtyMinCount(dto.getThirtyMinCount());
        report.setRecording(dto.getRecording());
        report.setUni(dto.getUni());
        report.setRegTrialLessonCount(dto.getRegTrialLessonCount());
        report.setNotRegTrialLessonCount(dto.getNotRegTrialLessonCount());
        report.setIncentive1(dto.getIncentive1());
        report.setIncentive2(dto.getIncentive2());
        report.setIncentive3(dto.getIncentive3());
        report.setIncentive4(dto.getIncentive4());

        reportRepository.save(report);
    }


    public SalaryTotalSummaryDTO getSalarySummary(Long branchId, YearMonth ym) {

        return reportRepository.getSalaryTotalSummary(branchId, ym.getYear(), ym.getMonthValue());

    }

}
