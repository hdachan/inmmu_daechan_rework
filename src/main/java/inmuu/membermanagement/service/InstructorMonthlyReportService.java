package inmuu.membermanagement.service;

import inmuu.membermanagement.controller.web.management.staffs.dto.InstructorManageListDTO;
import inmuu.membermanagement.entity.InstructorMonthlyReport;
import inmuu.membermanagement.repository.BranchRepository;
import inmuu.membermanagement.repository.InstructorMonthlyReportRepository;
import inmuu.membermanagement.repository.StaffRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class InstructorMonthlyReportService {

    private final StaffRepository staffRepository;
    private final BranchRepository branchRepository;
    private final InstructorMonthlyReportRepository reportRepository;

    /**
     * 매월 말일 자정에 실행 (크론: "0 0 0 L * ?")
     * 각 지점별로 강사 데이터(dto)를 조회하여, InstructorMonthlyReport 엔티티로 변환 후 DB 저장
     */

    /**
     * 매월 말일 자정에 자동 실행됩니다.
     */


    @Transactional
    @Scheduled(cron = "0 0 0 L * ?")
    public void generateMonthlyReport() {
        YearMonth now = YearMonth.now();
        generateMonthlyReportFor(now.getYear(), now.getMonthValue());
    }

    /**
     * 특정 연·월에 대해 리포트를 생성(업서트)합니다.
     * 테스트나 백필용으로 직접 호출하세요.
     */

    @Transactional
    public void generateMonthlyReportFor(int reportYear, int reportMonth) {

        LocalDate reportDate = LocalDate.of(reportYear, reportMonth,
                YearMonth.of(reportYear, reportMonth).lengthOfMonth());

        log.info("📌 {}년 {}월 리포트 생성 시작", reportYear, reportMonth);

        // (1) 기존 리포트 로드
        List<InstructorMonthlyReport> existing =
                reportRepository.findAllByReportYearAndReportMonth(reportYear, reportMonth);

        Map<String, InstructorMonthlyReport> existingMap = existing.stream()
                .collect(Collectors.toMap(
                        r -> r.getBranchId() + "#" + r.getStaffId() + "#" + r.getLoginId(),
                        Function.identity()
                ));

        List<InstructorMonthlyReport> toSave = new ArrayList<>();

        // (2) 지점·강사 DTO → 엔티티 upsert
        for (Long branchId : branchRepository.findAllBranchIds()) {
            List<InstructorManageListDTO> dtos =
                    staffRepository.findAllStaffManagement(branchId,reportYear,reportMonth,null ,Pageable.unpaged())
                            .getContent();

            for (InstructorManageListDTO dto : dtos) {

                String key = branchId + "#" + dto.getStaffId() + "#" + dto.getLoginId();

                boolean isExisting = existingMap.containsKey(key);

                InstructorMonthlyReport report = existingMap.getOrDefault(key,
                        InstructorMonthlyReport.builder()
                                .branchId(branchId)
                                .staffId(dto.getStaffId())
                                .loginId(dto.getLoginId())
                                .build()
                );

                // 필드 덮어쓰기
                report.setStaffName(dto.getStaffName());
                report.setBaseRate(dto.getBaseRate());

                if(!isExisting){
                    report.setExtraPay(0);
                }

                report.setReportYear(reportYear);
                report.setReportMonth(reportMonth);
                report.setReportDate(reportDate);
                report.setNeedPayOrPaidCount(dto.getNeedPayOrPaidCount());
                report.setDropCount(dto.getDropCount());
                report.setHoldingCount(dto.getHoldingCount());
                report.setOneHourCount(dto.getOneHourCount());
                report.setThirtyMinCount(dto.getThirtyMinCount());
                report.setRecording(dto.getRecording());
                report.setUni(dto.getUni());
                report.setTheory(dto.getTheory());
                report.setOneDay(dto.getOneDay());
                report.setRegTrialLessonCount(dto.getRegTrialLessonCount());
                report.setNotRegTrialLessonCount(dto.getNotRegTrialLessonCount());
                report.setIncentive1(dto.getIncentive1());
                report.setIncentive2(dto.getIncentive2());
                report.setIncentive3(dto.getIncentive3());
                report.setIncentive4(dto.getIncentive4());

                toSave.add(report);

            }
            log.info("📍 지점 {} 처리 완료 ({}명)", branchId, dtos.size());
        }

        // (3) insert/update
        reportRepository.saveAll(toSave);
        log.info("✅ {}년 {}월 리포트 저장 완료 (총 {}건)", reportYear, reportMonth, toSave.size());
    }

    //월별 리포트 조회
    @Transactional
    public Page<InstructorManageListDTO> getInstructorMonthlyReport(Long branchId, String staffName ,YearMonth yearMonth, Pageable pageRequest){

        return reportRepository.findManageList(
                branchId,
                yearMonth.getYear(),
                yearMonth.getMonthValue(),
                staffName,
                pageRequest
        );
    }

    public List<InstructorManageListDTO> getInstructorMonthlyReportNoPaging(Long branchId, String staffName ,YearMonth yearMonth) {
        return reportRepository.findManageListNoPaging(
                branchId,
                yearMonth.getYear(),
                yearMonth.getMonthValue(),
                staffName
        );
    }
}
