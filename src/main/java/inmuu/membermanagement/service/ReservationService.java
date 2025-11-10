package inmuu.membermanagement.service;

import inmuu.membermanagement.controller.api.reservation.dto.BandroomReservationRequestDTO;
import inmuu.membermanagement.controller.api.reservation.dto.TodayReservationRequestDTO;
import inmuu.membermanagement.controller.api.reservation.dto.TodayReservationDTO;
import inmuu.membermanagement.controller.api.reservation.dto.WeeklyReservationDTO;
import inmuu.membermanagement.entity.Room;
import inmuu.membermanagement.entity.RoomReservation;
import inmuu.membermanagement.entity.Staff;
import inmuu.membermanagement.enums.StaffRoleEnum;
import inmuu.membermanagement.repository.RoomRepository;
import inmuu.membermanagement.repository.RoomReservationRepository;
import inmuu.membermanagement.repository.StaffRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationService {

    private final RoomReservationRepository roomReservationRepository;
    private final RoomRepository roomRepository;
    private final StaffRepository staffRepository;

    /**
     * 특정 합주실의 주간 예약 현황을 조회한다.
     *
     * - 요청된 월요일 날짜(mondate)를 기준으로 해당 주의 토요일까지 예약 데이터를 조회한다
     * - 예약 정보는 RoomReservation 엔티티에서 조회하며, DTO로 변환하여 반환
     *
     * @param roomId 조회 대상 합주실의 ID
     * @param mondayDate 기준 주차의 월요일 날짜 (예: 2025-07-07)
     * @return 해당 주차의 예약 리스트 (WeeklyReservationDTO 목록)

     */
    @Transactional
    public List<WeeklyReservationDTO> getWeeklyReservations(Long roomId, LocalDate mondayDate) {

        // 예약 시간 포맷터 (출력용: HH:mm 형식)
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        // 주차의 마지막날 (토요일) 계산
        LocalDate saturday = mondayDate.plusDays(6);

        // roomId와 예약일 범위로 예약 데이터 조회
        List<RoomReservation> entities = roomReservationRepository
                .findByRoom_RoomIdAndReservedDateBetween(roomId, mondayDate, saturday);

        // 조회된 예약 데이터를 DTO로 변환하여 반환
        return entities.stream()
                .map(entity -> new WeeklyReservationDTO(
                        entity.getReservationId(),
                        entity.getStaff().getStaffId(),
                        entity.getStaff().getStaffName(),
                        entity.getReservedDate().toString(),
                        entity.getStartTime().format(timeFormatter),
                        entity.getRoom().getRoomId()
                ))
                .toList();
    }


    /**
     * 특정 합주실의 예약을 취소한다
     *
     * @param reservationId 취소할 특정 예약
     * @param userDetails 본사 직원 또는 관리자인지 스프링 시큐리티에서 검증
     *
     */
    @Transactional
    public void cancelReservation(Long reservationId, CustomUserDetails userDetails) {
        RoomReservation reservation = roomReservationRepository.findById(reservationId)
                .orElseThrow(() -> new EntityNotFoundException("예약을 찾을 수 없습니다."));

        //예약의 주인인지?
        boolean isOwner = reservation.getStaff().getStaffId().equals(userDetails.getStaffId());

        // 관리자인지?
        boolean isManager = userDetails.getStaffRoleEnum() == StaffRoleEnum.MANAGER || userDetails.getStaffRoleEnum() == StaffRoleEnum.HEADOFFICE;

        //예약자 또는 관리자가 아니면 취소 불가
        if (!isOwner && !isManager) {
            throw new AccessDeniedException("예약 취소 권한이 없습니다.");
        }

        // 예약 삭제
        roomReservationRepository.delete(reservation);
    }


    /**
     * 당일 예약
     *
     * @return
     *
     */
    public List<TodayReservationDTO> getTodayReservations() {

        LocalDate today = LocalDate.now();

        List<RoomReservation> reservations = roomReservationRepository.findAllByReservedDate(today);

        return reservations.stream()
                .map(rr -> {
                    String displayName = rr.getStaff().getStaffId() == 85L
                            ? rr.getGuestName()  // ✅ 현장예약 이름
                            : rr.getStaff().getStaffName(); // ✅ 일반 직원 이름

                    return new TodayReservationDTO(
                            rr.getReservationId(),
                            rr.getRoom().getRoomId(),
                            rr.getRoom().getFloor(),
                            rr.getRoom().getPurpose(),
                            rr.getRoom().getRoomName(),
                            displayName, // ✅ 조건 분기된 이름
                            rr.getStaff().getStaffId(),
                            rr.getStartTime(),
                            rr.getEndTime()
                    );
                })
                .collect(Collectors.toList());
    }

    //현장예약
    public void reserveToday(TodayReservationRequestDTO req) {

        Room room = roomRepository.findById(req.getRoomId())
                .orElseThrow();

        Staff guestStaff = staffRepository.findById(85L)
                .orElseThrow();

        roomReservationRepository.save(RoomReservation.builder()
                .room(room)
                .staff(guestStaff) // 항상 staff_id = 85
                .guestName(req.getGuestName())
                .reservedDate(req.getReservedDate())
                .startTime(LocalTime.parse(req.getStartTime()))
                .endTime(LocalTime.parse(req.getStartTime()).plusMinutes(30))
                .build());
    }

    //현장예약삭제
    @Transactional
    public void deleteGuestReservation(Long reservationId) {
        RoomReservation reservation = roomReservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("예약이 존재하지 않습니다."));
        if (!reservation.getReservedDate().equals(LocalDate.now())) {
            throw new IllegalStateException("당일 예약만 삭제할 수 있습니다.");
        }
        if (!reservation.getStaff().getStaffId().equals(85L)) {
            throw new AccessDeniedException("현장 예약만 삭제 가능합니다.");
        }
        roomReservationRepository.delete(reservation);
    }

    // 밴드 뷰 가져오기
    public List<WeeklyReservationDTO> getWeeklyReservations(Long roomId, LocalDate startDate, LocalDate endDate) {

        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

        List<RoomReservation> entities = roomReservationRepository
                .findByRoom_RoomIdAndReservedDateBetween(roomId, startDate, endDate);

        return entities.stream()
                .map(entity -> new WeeklyReservationDTO(
                        entity.getReservationId(),
                        entity.getStaff().getStaffId(),
                        entity.getGuestName(),
                        entity.getReservedDate().toString(),
                        entity.getStartTime().format(timeFormatter),
                        entity.getRoom().getRoomId()
                ))
                .toList();
    }

    //시간별 레슨방 예약
    //비밀번호 예약
    @Transactional
    public void reserveWithPassword(BandroomReservationRequestDTO req) {
        Room room = roomRepository.findById(req.getRoomId())
                .orElseThrow(() -> new EntityNotFoundException("방 정보가 존재하지 않습니다."));

        Staff staff = staffRepository.findById(85L) // 고정 staffId
                .orElseThrow(() -> new EntityNotFoundException("등록자 정보가 존재하지 않습니다."));

        LocalDate reservedDate = req.getReservedDate();
        LocalTime startTime = LocalTime.parse(req.getStartTime());
        int duration = req.getDurationMinutes();

        // 30분 단위로 나눌 예약 블록 개수 계산
        int blockCount = duration / 30;

        for (int i = 0; i < blockCount; i++) {
            LocalTime slotStart = startTime.plusMinutes(i * 30);
            boolean exists = roomReservationRepository.existsByRoomAndReservedDateAndStartTime(room, reservedDate, slotStart);
            if (exists) {
                throw new IllegalStateException("이미 예약된 시간이 포함되어 있습니다: " + slotStart);
            }
        }

        for (int i = 0; i < blockCount; i++) {
            LocalTime slotStart = startTime.plusMinutes(i * 30);
            LocalTime slotEnd = slotStart.plusMinutes(30);

            RoomReservation reservation = RoomReservation.builder()
                    .room(room)
                    .staff(staff)
                    .guestName(req.getGuestName())
                    .reservationPassword(req.getReservationPassword())
                    .reservedDate(reservedDate)
                    .startTime(slotStart)
                    .endTime(slotEnd)
                    .build();

            roomReservationRepository.save(reservation);
        }
    }


    @Transactional
    public boolean deleteIfAuthorizedOrPasswordMatches(Long reservationId,
                                                       String password,
                                                       boolean isManager) {
        //예약 확인
        Optional<RoomReservation> optional = roomReservationRepository.findById(reservationId);

        //예약이 존재하지 않음
        if (optional.isEmpty()) return false;

        // 객체에서 실제 값을 꺼내는 메서드
        RoomReservation reservation = optional.get();

        // 관리자라면 비밀번호 없이 삭제 가능
        if (isManager) {
            roomReservationRepository.delete(reservation);
            return true;
        }

        log.info("비밀번호확인");
        log.info(reservation.getReservationPassword());// DB
        log.info(password);// 사용자 입력

        // 일반 사용자(GUEST)라면 비밀번호 체크
        if (!Objects.equals(reservation.getReservationPassword(), password)) {
            return false;
        }

        roomReservationRepository.delete(reservation);

        return true;
    }


}