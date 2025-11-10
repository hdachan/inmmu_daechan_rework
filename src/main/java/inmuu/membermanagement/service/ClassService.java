package inmuu.membermanagement.service;

import inmuu.membermanagement.controller.api.instructor.dto.AttendanceRequestDTO;
import inmuu.membermanagement.controller.api.instructor.dto.DropHoldingDTO;
import inmuu.membermanagement.controller.api.instructor.dto.DropHoldingListDTO;
import inmuu.membermanagement.controller.api.instructor.dto.OneDayClassListDTO;
import inmuu.membermanagement.controller.api.management.classes.dto.*;
import inmuu.membermanagement.controller.web.management.classes.dto.SessionFormDTO;
import inmuu.membermanagement.dto.*;
import inmuu.membermanagement.entity.*;
import inmuu.membermanagement.enums.*;
import inmuu.membermanagement.exception.InvalidSessionPurchaseException;
import inmuu.membermanagement.exception.ResourceNotFoundException;
import inmuu.membermanagement.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
@Slf4j
public class ClassService {

    private final ClassRepository classRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final StaffRepository staffRepository;
    private final BranchRepository branchRepository;
    private final ClassHistoryRepository classHistoryRepository;
    private final InmuuSessionRepository inmuuSessionRepository;
    private final PayHistoryRepository payHistoryRepository;
    private final ClassHistoryService classHistoryService;
    private final AttendanceService attendanceService;

    //클래스 등록 서비스
    @Transactional
    public ClassEntity registerClass(ClassRegisterDTO dto) {

        log.info("📌 DTO classDuration = {}", dto.getClassDuration());

          // 1) 존재 검증: ResourceNotFoundException 으로 통일
            User user = userRepository.findById(dto.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", dto.getUserId()));

        Course course = courseRepository.findByCourseName(dto.getCourseName())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course", dto.getCourseName()));

            Staff staff = staffRepository.findById(dto.getStaffId())
                    .orElseThrow(() -> new ResourceNotFoundException("Staff", dto.getStaffId()));
            Branch branch = branchRepository.findById(dto.getBranchId())
                    .orElseThrow(() -> new ResourceNotFoundException("Branch", dto.getBranchId()));

            //2) 비즈니스 로직

        LocalDate joinAt = user.getJoinAt();
        LocalDate now    = LocalDate.now();

        // 가입일이 이번 달 이전이고, 아직 미등록 상태라면
        if (joinAt.isBefore(now.withDayOfMonth(1))
                && user.getRegStatus() == RegStatusEnum.NOT_REG) {

            user.markAsNotRegisteredLater();
            user.updateJoinAt(LocalDate.now());

            log.info("추후 등록");
        }else{
            //등록 상태로 변경
            user.markAsRegistered();
        }
            ClassEntity classEntity = ClassEntity.builder()
                    .user(user)
                    .course(course)
                    .staff(staff)
                    .branch(branch)
                    .startAt(LocalDate.now())
                    .dropAt(null)
                    .classStatus(ClassStatusEnum.NEED_PAY)
                    .classDuration(dto.getClassDuration())
                    .classMemo(null)
                    .build();

            return classRepository.save(classEntity);

    }

    //클래스 목록
    @Transactional(readOnly = true)
    public Page<ClassListDTO> getClassList(

            Long branchId,
            String searchTerm,
            Long courseId,
            Long staffId,
            ClassStatusEnum classStatus,
            ClassDurationEnum classDuration,
            LocalDate month,
            Pageable pageable

    ) {

        // 1️⃣ 클래스 목록 조회 (페이징 적용)
        Page<ClassEntity> classEntities = classRepository.findClassesWithMonthFilter(
                branchId, searchTerm, courseId, staffId, classStatus, classDuration, month, pageable);

        // 2️⃣ classId 리스트 추출
        List<Long> classIds = classEntities.stream()
                .map(ClassEntity::getClassId)
                .toList();

        // 2-1️⃣ 만약 조회 대상이 없으면 빈 페이지 리턴
        if (classIds.isEmpty()) {
            return Page.empty(pageable);
        }

        // 3️⃣ 인터페이스 프로젝션으로 한 번에 조회
        List<SessionBalanceProjection> raw = inmuuSessionRepository
                .findSessionAndHistoryCounts(classIds);

        // 4️⃣ 프로젝션 → DTO 매핑
        Map<Long, SessionBalanceTotalClassDTO> sessionAndHistoryMap = raw.stream()
                .collect(Collectors.toMap(
                        SessionBalanceProjection::getClassId,
                        p -> {
                            // 1) 두-인자 생성자로 balance, totalClassCount 세팅
                            SessionBalanceTotalClassDTO dto =
                                    new SessionBalanceTotalClassDTO(
                                            p.getBalance() != null ? p.getBalance() : 0,
                                            p.getTotalClassCount() != null ? p.getTotalClassCount() : 0
                                    );
                            // 2) 나머지 필드 세팅
                            dto.setClassId(p.getClassId());
                            dto.setLatestRound(p.getLatestRound());
                            return dto;
                        }
                ));

        // 5️⃣ ClassEntity → ClassListDTO 변환 및 페이징 유지
        return classEntities.map(c -> {
            SessionBalanceTotalClassDTO sessionHistoryData =
                    sessionAndHistoryMap.getOrDefault(
                            c.getClassId(),
                            new SessionBalanceTotalClassDTO(0, 0)  // 기본값
                    );

            return new ClassListDTO(
                    c.getClassId(),
                    c.getUser().getUsername(),
                    c.getUser().getPhone(),
                    c.getCourse().getCourseName(),
                    c.getStaff().getStaffName(),
                    c.getStartAt(),
                    c.getDropAt(),
                    c.getClassStatus(),
                    sessionHistoryData.getBalance(),         // 세션 잔여 회차
                    sessionHistoryData.getTotalClassCount(), // 총 수업 횟수
                    c.getClassDuration().name(),
                    c.getClassMemo() != null ? c.getClassMemo() : "",
                    sessionHistoryData.getLatestRound()
            );
        });
    }

    //강사 출석부
    @Transactional(readOnly = true)
    public Page<UserAttendListDTO> userAttendListPage(
            String searchTerm,
            LocalDate month,
            Long staffId,
            Pageable pageable
    ) {
        Integer yearParam = null;
        Integer monthParam = null;
        if (month != null) {
            yearParam = month.getYear();        // 2025
            monthParam = month.getMonthValue(); // 5
        }

        // 1. classId만 페이징 처리하여 조회 (불필요한 JOIN 제거)
        Page<Long> classIdPage = classRepository.findClassIdsByStaffId(searchTerm, yearParam, monthParam ,staffId, pageable);
        List<Long> classIds = classIdPage.getContent();

        if (classIds.isEmpty()) {
            return Page.empty(pageable);
        }

        // 2. classId 리스트를 사용하여 JOIN FETCH로 데이터 조회
        List<ClassEntity> classes = classRepository.findClassesWithDetails(classIds);

        // 3. 인터페이스 프로젝션으로 세션 잔여 회차 & 총 수업 횟수 조회
        List<SessionBalanceProjection> raw = inmuuSessionRepository
                .findSessionAndHistoryCounts(classIds);

        // 4. 프로젝션 → SessionBalanceTotalClassDTO 매핑
        Map<Long, SessionBalanceTotalClassDTO> sessionAndHistoryMap = raw.stream()
                .collect(Collectors.toMap(
                        SessionBalanceProjection::getClassId,
                        p -> {
                            // 두-인자 생성자로 balance, totalClassCount 세팅
                            SessionBalanceTotalClassDTO dto =
                                    new SessionBalanceTotalClassDTO(
                                            p.getBalance() != null ? p.getBalance() : 0,
                                            p.getTotalClassCount() != null ? p.getTotalClassCount() : 0
                                    );
                            // 세터로 나머지 필드 채우기
                            dto.setClassId(p.getClassId());
                            dto.setLatestRound(p.getLatestRound());
                            return dto;
                        }
                ));

        // 5. DTO 변환 & 페이징 적용
        List<UserAttendListDTO> attendList = classes.stream()
                .map(c -> {
                    SessionBalanceTotalClassDTO sessionHistoryData = sessionAndHistoryMap.getOrDefault(
                            c.getClassId(),
                            new SessionBalanceTotalClassDTO(0, 0)
                    );

                    return new UserAttendListDTO(
                            c.getUser().getUsername(),
                            c.getUser().getPhone(),
                            c.getUser().getSecondPhone(),
                            c.getCourse().getCourseName(),
                            c.getClassId(),
                            c.getClassStatus(),
                            c.getStartAt(),
                            c.getClassMemo(),
                            c.getClassDuration(),
                            c.getClassStatus(),
                            sessionHistoryData.getBalance(),         // 세션 잔여 회차
                            sessionHistoryData.getTotalClassCount(), // 총 수업 횟수
                            sessionHistoryData.getLatestRound()      // 최신 회차
                    );
                })
                .toList();

        return new PageImpl<>(attendList, pageable, classIdPage.getTotalElements());
    }


    @Transactional(readOnly = true)
    public DropHoldingListDTO getDropAndHolding (Long staffId) {

        //수강종료와 홀딩 상태의 클래스들을 가져옴
        List<ClassEntity> classes = classRepository.findDropAndHoldingClasses(staffId);

        //데이터가 없으면 빈 리스트 반환 (null 방지)
        if (classes.isEmpty()) {
            return new DropHoldingListDTO(Collections.emptyList(), 0);
        }

        // classId 리스트 추출
        List<Long> classIds = classes.stream()
                .map(ClassEntity::getClassId)
                .toList();

        // sessionAndHistoryMap은 classIds를 넘겨 받으면 잔여회차, 출석행갯수, 가장 마지막 진행회차 조회 가능
        Map<Long, SessionBalanceTotalClassDTO> sessionAndHistoryMap = getSessionAndHistoryData(classIds);

        List<DropHoldingDTO> dtoList = classes.stream()

                .map(c -> {
                    SessionBalanceTotalClassDTO sessionHistoryData = sessionAndHistoryMap.getOrDefault(c.getClassId(), new SessionBalanceTotalClassDTO(0, 0));
                    return new DropHoldingDTO(
                            c.getUser().getUsername(),
                            c.getClassStatus(),
                            c.getStartAt(),
                            c.getDropAt(),
                            sessionHistoryData.getBalance(),
                            sessionHistoryData.getLatestRound(),
                            c.getClassMemo()
                    );
                })
                .toList();

        return new DropHoldingListDTO(dtoList, dtoList.size()); // ✅ 총 개수 포함하여 반환
    }

    public Map<Long, SessionBalanceTotalClassDTO> getSessionAndHistoryData(List<Long> classIds) {
        List<SessionBalanceProjection> dataList =
                inmuuSessionRepository.findSessionAndHistoryCounts(classIds);

        return dataList.stream()
                .collect(Collectors.toMap(
                        SessionBalanceProjection::getClassId,
                        p -> {
                            // 두-인자 생성자로 balance, totalClassCount 세팅
                            SessionBalanceTotalClassDTO dto =
                                    new SessionBalanceTotalClassDTO(
                                            p.getBalance() != null ? p.getBalance() : 0,
                                            p.getTotalClassCount() != null ? p.getTotalClassCount() : 0
                                    );
                            // 나머지 필드 채우기
                            dto.setClassId(p.getClassId());
                            dto.setLatestRound(p.getLatestRound());
                            return dto;
                        },
                        // 중복 키 충돌 시 첫번째 값 유지
                        (a, b) -> a
                ));
    }


    //클래스 메모 클래스 상태 조회
    public ClassEditDTO getClassMemoAndStatus(Long classId) {
        return classRepository.findClassMemoAndStatus(classId)
                .orElseThrow(() -> new EntityNotFoundException("클래스를 찾을 수 없습니다. ID: " + classId));
    }

     //클래스 수정
    @Transactional
    public void updateClass(Long classId, ClassEditDTO updateDTO) {
        if (classId == null || classId <= 0) {
            throw new IllegalArgumentException("유효하지 않은 classId: " + classId);
        }

        if (updateDTO == null) {
            throw new IllegalArgumentException("업데이트할 데이터가 없습니다.");
        }

        ClassEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("해당 클래스를 찾을 수 없습니다."));

        Course course = courseRepository.findById(updateDTO.getCourseId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Course", updateDTO.getCourseId()));

        classEntity.updateMemo(updateDTO.getClassMemo());

        if(updateDTO.getCourseId() != null){
            classEntity.updateCourse(course);
        }

        if(updateDTO.getClassDuration() != null){
            classEntity.updateClassDuration(updateDTO.getClassDuration());
        }

        ClassStatusEnum requestedStatus = updateDTO.getClassStatus();

        if (requestedStatus != null && "RETURN".equals(requestedStatus.name())) {
            // 복귀 처리
            Session session = inmuuSessionRepository.findByClassId(classId)
                    .orElseThrow(() -> new EntityNotFoundException("수강권 정보를 찾을 수 없습니다."));
            classEntity.restoreBasedOnBalance(session.getBalance());
        }
        // HOLDING 또는 DROP 처리
        else if (requestedStatus == ClassStatusEnum.HOLDING || requestedStatus == ClassStatusEnum.DROP) {
            classEntity.markAsDropped(requestedStatus);
        }
        else if (requestedStatus == ClassStatusEnum.REASSIGNMENT) {
            classEntity.markAsReassignment(requestedStatus);
        }

        // 상태 변경 없이 메모만 수정하는 경우
        else {
            log.info("✅ 상태 변경 없이 메모만 수정합니다.");
        }
        classRepository.save(classEntity); // 변경 감지
    }


    //세션 등록 폼
    public SessionFormDTO getSessionForm(Long classId) {
        return classRepository.findSessionFormByClassId(classId)
                .orElseThrow(() -> new EntityNotFoundException("클래스를 찾을 수 없습니다. ID: " + classId));
    }

    //수강권 구입
    @Transactional
    public void registerSessionAndPayHistory (Long classId, int sessionCount, PayMethodNameEnum payMethod, LocalDate purchaseDate){
        // 클래스 엔티티 조회
        ClassEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("해당 클래스를 찾을 수 없습니다. ID: " + classId));

        Session session = inmuuSessionRepository.findByClassId(classId)
                .orElseGet(() -> {
                   log.info("새로운 Session 생성 - classId {}", classId);
                   return new Session(null, classEntity, 0,null);
                });

        ClassStatusEnum classStatus = classEntity.getClassStatus();

        if (classStatus == ClassStatusEnum.DROP || classStatus == ClassStatusEnum.HOLDING) {
            throw new InvalidSessionPurchaseException("수강 종료 또는 홀딩 상태에서는 수강권을 구매할 수 없습니다.");
        }

        session.increaseBalance(sessionCount);
        inmuuSessionRepository.save(session);

        updateSessionBalance(classId, session.getBalance());
        PayHistory payHistory = PayHistory.createPayHistory(session, classEntity, sessionCount, purchaseDate ,PayStatusNameEnum.PAYMENT, payMethod, null);

        payHistoryRepository.save(payHistory);

        log.info("✅ 수강권 등록 완료 - classId: {}, sessionCount: {}, balance: {}, payMethod: {}, payDate: {}",
                classId, sessionCount, session.getBalance(), payMethod, purchaseDate);
    }

    //잔여 수강권 조회
    public int getSessionBalance(Long classId) {
        return inmuuSessionRepository.getSessionBalanceByClassId(classId)
                .orElse(0);  //  만약 세션이 없으면 기본값 0 반환
    }

    //수강권 환불
    @Transactional
    public void refundSessionAndPayHistory(Long classId, int sessionCount, PayMethodNameEnum payMethod, PayRefundDetailEnum payRefund, LocalDate refundDate) {

        ClassEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("해당 클래스를 찾을 수 없습니다. ID: " + classId));

        Session session = inmuuSessionRepository.findByClassId(classId)
                .orElseThrow(() -> new EntityNotFoundException("해당 세션을 찾을 수 없습니다. classId: " + classId));

        ClassStatusEnum classStatus = classEntity.getClassStatus();

        if (classStatus == ClassStatusEnum.DROP || classStatus == ClassStatusEnum.HOLDING) {
            throw new InvalidSessionPurchaseException("수강 종료 또는 홀딩 상태에서는 수강권을 구매할 수 없습니다.");
        }

        if (session.getBalance() < 1) {
            throw new IllegalArgumentException("환불할 수강권이 없습니다.");
        }

        if (sessionCount > session.getBalance()) {
            throw new IllegalArgumentException("환불 회차는 잔여 회차보다 작아야 합니다.");
        }

        //수강권 감소
        session.decreaseBalance(sessionCount);
        inmuuSessionRepository.save(session);

        //수강 상태 변동
        updateSessionBalance(classId, session.getBalance());

        PayHistory payHistory = PayHistory.createPayHistory(session, classEntity, sessionCount, refundDate ,PayStatusNameEnum.REFUND, payMethod, payRefund);
        payHistoryRepository.save(payHistory);


        log.info("✅ 환불 완료 - classId: {}, refundCount: {}, 남은 회차: {}",
                classId, sessionCount, session.getBalance());
    }

    //결제 이력 조회
    public List<PayHistoryDTO> getPayHistory(Long classId) {
        // ✅ 클래스 ID 유효성 검사
        boolean exists = classRepository.existsById(classId);
        if (!exists) {
            throw new EntityNotFoundException("해당 클래스를 찾을 수 없습니다. ID: " + classId);
        }

        // ✅ 결제 히스토리 조회
        List<PayHistoryDTO> payHistoryList = payHistoryRepository.findPayHistoryByClassId(classId);

        return payHistoryList;
    }

    //수강권 업데이트
    public void updateSessionBalance(Long classId, int balance){

        ClassEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("클래스를 찾을 수 없습니다."));

        classEntity.updateStatusBasedOnBalance(balance);
        classRepository.save(classEntity);
    }

    //클래스 삭제
    @Transactional
    public void deleteClass(Long classId){

        ClassEntity classEntity = classRepository.findById(classId)
                .orElseThrow(()-> new EntityNotFoundException("삭제하려는 CLASS가 없습니다"));

        User user = userRepository.findById(classEntity.getUser().getUserId()).orElseThrow(() -> new IllegalArgumentException("해당 회원을 찾을 수 없습니다"));

        boolean hasHistoryThisMonth = classHistoryRepository.existsThisMonthHistory(classId);

        if (hasHistoryThisMonth) {
            throw new IllegalStateException("이번 달 수업 이력이 있는 클래스는 삭제할 수 없습니다.");
        }

        if(classEntity.isDeleted()){
            throw new IllegalArgumentException("이미 삭제된 클래스입니다.");
        }

        //class 소프트 삭제 처리
        classEntity.softDelete();

        //Session 소프트 삭제 처리
        inmuuSessionRepository.findByClassEntityAndDeletedAtIsNull(classEntity).ifPresent(Session::softDelete);
        //if(session.isPresent()) {session.get().softDelete}

        // ClassHistory 소프트 삭제 처리
        classHistoryRepository.findAllByClassEntityAndDeletedAtIsNull(classEntity)
                .forEach(ClassHistory::softDelete);


        user.markAsNotRegistered();
    }

    @Transactional(readOnly = true)
    public ClassStatusDTO getClassStatusCount(Long branchId){

        if(!branchRepository.existsById(branchId)){
            throw new ResourceNotFoundException("Branch",branchId);
        }

        return classRepository.findClassStatusCounts(branchId);

    }

    @Transactional
    public ClassEntity registerOneDayAndAttend(ClassRegisterDTO dto){

        log.info("💚💚💚💚💚 클래스 duration - {}",dto.getClassDuration());

        ClassEntity saved = registerClass(dto);

        registerSessionAndPayHistory(

                saved.getClassId(),
                1,
                dto.getPayMethod(),
                LocalDate.now()

        );

        AttendanceRequestDTO attendanceReq = new AttendanceRequestDTO();
        attendanceReq.setClassId(saved.getClassId());
        attendanceReq.setStatus(AttendanceStatusEnum.ATTENDANCE);

        // round 는 서비스가 자동 계산하므로 넘어가지 않아도 됩니다
        attendanceService.MarkAttendance(attendanceReq);

        return saved;
    }

    @Transactional(readOnly = true)
    public List<OneDayClassListDTO> getOneDayClassForMonth(
            Long staffId, int year, int month) {

        YearMonth ym    = YearMonth.of(year, month);
        LocalDate start = ym.atDay(1);
        LocalDate end   = ym.atEndOfMonth();

        List<OneDayClassListDTO> list = classRepository.findOneDayClassesByStaffAndPeriod(
                staffId, start, end
        );

        return list;
    }


}


