package inmuu.membermanagement.service;

import inmuu.membermanagement.entity.InstructorMonthlyReport;
import inmuu.membermanagement.entity.Staff;
import inmuu.membermanagement.repository.InstructorMonthlyReportRepository;
import inmuu.membermanagement.repository.StaffRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.YearMonth;

@Service
@RequiredArgsConstructor
public class BaseRateService {

    private final StaffRepository staffRepo;
    private final InstructorMonthlyReportRepository reportRepo;

    @Transactional
    public void updateBaseRate(Long staffId, YearMonth yearMonth, Integer baseRate) {
        YearMonth now = YearMonth.now();
        if (yearMonth.equals(now)) {
            Staff staff = staffRepo.findById(staffId)
                    .orElseThrow(() -> new EntityNotFoundException("강사를 찾을 수 없습니다."));
            staff.updateBaseRate(baseRate);
            // save 불필요: 영속성 컨텍스트에서 변경 감지로 반영
        } else {
            InstructorMonthlyReport rpt = reportRepo
                    .findByStaffIdAndReportYearAndReportMonth(
                            staffId,
                            yearMonth.getYear(), yearMonth.getMonthValue()
                    )
                    .orElseThrow(() -> new EntityNotFoundException("해당 월 리포트를 찾을 수 없습니다."));
            rpt.setBaseRate(baseRate);
        }
    }
}
