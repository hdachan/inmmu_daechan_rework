package inmuu.membermanagement.service;

import inmuu.membermanagement.controller.api.instructor.dto.AttendanceRequestDTO;
import inmuu.membermanagement.entity.ClassEntity;
import inmuu.membermanagement.entity.ClassHistory;
import inmuu.membermanagement.entity.Session;
import inmuu.membermanagement.enums.ClassStatusEnum;
import inmuu.membermanagement.repository.ClassHistoryRepository;
import inmuu.membermanagement.repository.ClassRepository;
import inmuu.membermanagement.repository.InmuuSessionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final ClassRepository classRepository;
    private final InmuuSessionRepository inmuuSessionRepository;
    private final ClassHistoryRepository classHistoryRepository;

    //출석처리
    @Transactional
    public void MarkAttendance(AttendanceRequestDTO requestDTO) {

        Long classId = requestDTO.getClassId();

        // 1. 클래스 & 세션 조회
        ClassEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("해당 클래스를 찾을 수 없습니다. ID: " + classId));

        Session session = inmuuSessionRepository.findByClassId(classId)
                .orElseThrow(() -> new EntityNotFoundException("수강권을 먼저 충전해 주세요"));

        if (session.getBalance() <= -10) {
            throw new IllegalArgumentException("남은 회차가 없습니다.");
        }


        ClassStatusEnum classStatus = classEntity.getClassStatus();

        if(classStatus == ClassStatusEnum.DROP || classStatus == ClassStatusEnum.HOLDING ){

            throw new IllegalArgumentException("수강종료 또는 홀딩시에는 출석 처리가 불가합니다.");
        }

        // 원데이 클래스일시는 날짜가 null, AttendanceAt 오늘 날짜 삽입
        LocalDate requestedDate = requestDTO.getAttendanceAt() != null
                ? requestDTO.getAttendanceAt()
                : LocalDate.now();

        // 2. 자동 회차 계산
        int roundFirst = 1, roundSecond = 1;
        //DB에서
        Optional<ClassHistory> latestOpt = classHistoryRepository.findLatestByClassId(classId);

        if (latestOpt.isPresent()) {
            ClassHistory latest = latestOpt.get();


            LocalDate lastAttendedDate = latest.getAttendedAt();

            if (requestedDate.isBefore(lastAttendedDate)) {
                throw new IllegalArgumentException(
                        "출석일은 최근 출석일(" +
                                lastAttendedDate +
                                ") 이후만 지정할 수 있습니다."
                );
            }

            roundFirst = latest.getRoundFirst();
            roundSecond = latest.getRoundSecond();

            if (roundSecond >= 4) {
                roundFirst ++;
                roundSecond = 1;
            } else {
                roundSecond ++;
            }
        }

        //출석 이력 저장
        ClassHistory classHistory = new ClassHistory(classEntity, session ,requestedDate,classEntity.getClassDuration(),requestDTO.getStatus(), roundFirst, roundSecond);
        classHistoryRepository.save(classHistory);

        //세션 차감
        session.decreaseBalance(1);

        classEntity.updateStatusBasedOnBalance(session.getBalance());
        classRepository.save(classEntity);

    }

}
