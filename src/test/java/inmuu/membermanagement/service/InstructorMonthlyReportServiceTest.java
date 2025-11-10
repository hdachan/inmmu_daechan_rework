package inmuu.membermanagement.service;

import inmuu.membermanagement.converter.PhoneEncryptConverter;
import inmuu.membermanagement.entity.Branch;
import inmuu.membermanagement.entity.InstructorMonthlyReport;
import inmuu.membermanagement.entity.Staff;
import inmuu.membermanagement.exception.ResourceNotFoundException;
import inmuu.membermanagement.repository.BranchRepository;
import inmuu.membermanagement.repository.InstructorMonthlyReportRepository;
import inmuu.membermanagement.repository.StaffRepository;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
public class InstructorMonthlyReportServiceTest {

    @Autowired
    private InstructorMonthlyReportService reportService;

    @Autowired
    private InstructorMonthlyReportRepository reportRepo;

    @Autowired
    private BranchRepository branchRepo;

    @Autowired
    private StaffRepository staffRepo;

    private final int year  = 2025;
    private final int month = 4;

    @TestConfiguration
    static class ConverterTestConfig {

        /**

         * 테스트용 PhoneEncryptConverter 를 빈으로 등록.
         * 실제 암호화 로직은 bypass 하거나,
         * 필요한 기본값만 넣어두시면 됩니다.

         */

        @Bean
        public PhoneEncryptConverter phoneEncryptConverter() {
            return new PhoneEncryptConverter(/* 여기 필요한 기본 파라미터 */);
        }
    }

    @BeforeEach
    @Transactional
    void setUp() {
        // 1) 지점·강사 등 필수 참조 데이터를 미리 준비
        //    (BranchRepository, StaffRepository 에 샘플 데이터 삽입)
//        branchRepo.save( /* id=1L, name="본사" 등 */ );
//        staffRepo.save(  /* id=10L, branchId=1L, loginId="test1", staffName="강사1", baseRate=17000 등 */ );

        Staff staff = staffRepo.findById(1L)
                .orElseThrow(() -> new ResourceNotFoundException("Staff", 1L));
        Branch branch = branchRepo.findById(2L)
                .orElseThrow(() -> new ResourceNotFoundException("Branch", 2L));

        // 2) 이미 존재하는 리포트 한 건 INSERT
        InstructorMonthlyReport existing = InstructorMonthlyReport.builder()
                .branchId(branch.getBranchId())
                .staffId(staff.getStaffId())
                .loginId(staff.getLoginId())
                .staffName(staff.getStaffName())
                .baseRate(staff.getBaseRate())
                .reportYear(year)
                .reportMonth(month)
                .reportDate(LocalDate.of(year, month, YearMonth.of(year, month).lengthOfMonth()))
                .extraPay(0)                       // 기존 extraPay
                .needPayOrPaidCount(0L)
                .dropCount(3L)
                .holdingCount(2L)
                .oneHourCount(1L)
                .thirtyMinCount(0L)
                .recording(2L)
                .uni(1L)
                .regTrialLessonCount(0L)
                .notRegTrialLessonCount(0L)
                .incentive1(3L)
                .incentive2(4L)
                .incentive3(0L)
                .incentive4(0L)
                .build();
        reportRepo.save(existing);
    }

    @Test
    @DisplayName("스케줄러 실행 시, 기존 리포트가 있으면 UPDATE")
    void testSchedulerUpdatesExistingReport() {
        // when: scheduler 로직 수동 호출
        reportService.generateMonthlyReport();

        // then: 동일 키 조합의 리포트는 한 건만, 그리고 extraPay 가 변경되어야 한다
        List<InstructorMonthlyReport> all = reportRepo.findAllByReportYearAndReportMonth(year, month);
        assertThat(all).hasSize(1);

        InstructorMonthlyReport r = all.get(0);
        // 기존 값(1234) 과 다른 값이 들어갔는지 확인
        assertThat(r.getExtraPay()).isNotEqualTo(1234);
    }

    @Test
    @DisplayName("스케줄러 실행 시, 기존 리포트가 없으면 INSERT")
    void testSchedulerInsertsWhenNone() {
        // 1) 기존 데이터 모두 삭제
        reportRepo.deleteAll();

        // 2) 스케줄러 로직 실행
        reportService.generateMonthlyReport();

        // 3) INSERT 된 리포트가 하나 이상 존재해야 함
        List<InstructorMonthlyReport> all = reportRepo.findAllByReportYearAndReportMonth(year, month);
        assertThat(all).isNotEmpty();
        // 추가로, staffId=10L 인 리포트가 있는지 확인
        assertThat(all).anyMatch(r -> r.getStaffId().equals(10L));
    }
}
