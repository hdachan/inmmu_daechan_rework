package inmuu.membermanagement.service;

import inmuu.membermanagement.controller.api.instructor.dto.ClassHistoryListDTO;
import inmuu.membermanagement.entity.ClassHistory;
import inmuu.membermanagement.entity.Session;
import inmuu.membermanagement.enums.StaffRoleEnum;
import inmuu.membermanagement.repository.ClassHistoryRepository;
import inmuu.membermanagement.repository.InmuuSessionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Slf4j
@Service
public class ClassHistoryService {

    private ClassHistoryRepository classHistoryRepository;
    private InmuuSessionRepository inmuuSessionRepository;

    public ClassHistoryService(ClassHistoryRepository classHistoryRepository, InmuuSessionRepository inmuuSessionRepository) {
        this.classHistoryRepository = classHistoryRepository;
        this.inmuuSessionRepository = inmuuSessionRepository;
    }

    @Transactional(readOnly = true)
    public List<ClassHistoryListDTO> getClassHistory(Long classId, int year, int month) {

        YearMonth ym    = YearMonth.of(year, month);
        LocalDate start = LocalDate.from(ym.atDay(1).atStartOfDay());
        LocalDate end   = LocalDate.from(ym.atEndOfMonth().atStartOfDay());

        return classHistoryRepository.getClassHistoryByClassId(classId, start, end);

    }

    //출석 취소
    @Transactional
    public void cancelLatestAttendance(Long classId, StaffRoleEnum role) {

        ClassHistory latest = classHistoryRepository.findLatestByClassId(classId)
                .orElseThrow(() -> new EntityNotFoundException("출석 이력이 없습니다."));

        // 2) 역할별 분기
        if (role == StaffRoleEnum.INSTRUCTOR) {

            // ★ 강사 권한인 경우: “당월 출석만 취소” 체크

            YearMonth now = YearMonth.now();
            YearMonth attendedMonth = YearMonth.from(latest.getAttendedAt());

            if (!now.equals(attendedMonth)) {
                throw new IllegalArgumentException("당월 출석만 취소할 수 있습니다.");
            }
        }
        // 출석 이력 삭제
        classHistoryRepository.delete(latest);

        // 잔여회차 복원
        Session session = inmuuSessionRepository.findById(latest.getSession().getSessionId())
                .orElseThrow(() -> new EntityNotFoundException("세션 정보가 없습니다."));
        session.increaseBalance(1); // 잔여 회차 +1
    }
}
