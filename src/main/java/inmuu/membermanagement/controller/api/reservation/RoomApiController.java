package inmuu.membermanagement.controller.api.reservation;

import inmuu.membermanagement.controller.api.reservation.dto.TodayReservationRequestDTO;
import inmuu.membermanagement.controller.api.reservation.dto.RoomReservationRequestDTO;
import inmuu.membermanagement.controller.api.reservation.dto.TodayReservationDTO;
import inmuu.membermanagement.controller.api.reservation.dto.WeeklyReservationDTO;
import inmuu.membermanagement.controller.web.reservation.dto.RoomDTO;
import inmuu.membermanagement.enums.StaffRoleEnum;
import inmuu.membermanagement.repository.ReservationWeekSettingRepository;
import inmuu.membermanagement.service.CustomUserDetails;
import inmuu.membermanagement.service.ReservationService;
import inmuu.membermanagement.service.RoomService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

/**
 * 강사 레슨실/현장 예약 관련 API 컨트롤러
 * ROLE_MANAGER/ROLE_HEADOFFICE(운영자) - 모든 예약을 컨트롤
 * ROLE_INSTRUCTOR (강사) - 매주 토요일 오후 10시에 스케쥴러 동작 ->
 * ROLE_RESERVATION (현장예약전용) - 현장에서 예약 및 삭제를 할 수 있다
 * ROLE_GUEST (수강생전용) - 현장예약현황을 조회할 수 있다
 */

@Slf4j
@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class RoomApiController {

    private final RoomService roomService;
    private final ReservationService reservationService;
    private final ReservationWeekSettingRepository reservationWeekSettingRepository;

    /**
     * [스케쥴러에서 자동으로 셋팅된 예약 날짜를 뷰에 전송]
     * @return ReservationWeekSetting.id, startDate, endDate, openedAt
     */
    @GetMapping("/week-setting")
    public ResponseEntity<?> getCurrentWeekSetting() {

        return reservationWeekSettingRepository.findTopByOrderByStartDateDesc()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * [지점별 레슨방 정보를 반환한다]
     * @param userDetails
     * @return RoomDTO{ roomId, roomName, floor, purpose, roomDetail }
     */

    // branch에 해당하는 룸 정보 반환
    @GetMapping("/rooms/by-branch")
    public List<RoomDTO> getRoomsByBranch(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) {
            return List.of(); // 또는 401 반환
        }
        Long branchId = userDetails.getBranchId();
        return roomService.getRoomsByBranch(branchId);
    }

    /**
     * [강사 및 운영자가 레슨방 예약 요청을 등록한다]
     * 조건: ROLE_INSTRUCTOR, ROLE_MANAGER, ROLE_HEADOFFICE 권한만 예약 가능
     *
     * 설명: 요청받은 시간 슬롯 리스트(reservations)를 기반으로 특정 레슨방 예약을 생성함
     *      한 번의 요청에 여러개의 예약 슬록 등록 가능
     * 예외: 예약 불가능한 시간대가 포함되어 있을 경우 IllegalStateException 발생
     *
     * @param userDetails 로그인 사용자 정보 (권한 및 staffId 추출용)
     * @param requestDTO RoomReservationRequestDTO{roomId, reservations} <List로 여러 예약을 받음>
     * @return 성공시 200 OK, 실패시 400 BadRequest 반환
     */

    //예약
    @PostMapping("/reserve")
    public ResponseEntity<?> reserveRooms(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody RoomReservationRequestDTO requestDTO
    ) {
        if (userDetails == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        try {
            roomService.reserveRoomSlots(

                    requestDTO.getRoomId(),
                    userDetails.getStaffId(),
                    requestDTO.getReservations()
            );

            return ResponseEntity.ok().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    /**
     * [레슨방의 주간 예약 목록을 전송하는 API]
     *
     * @param roomId - roomId별 예약 내역 조회
     * @param mondayDate 예약 조회 범위 설정을 위해 해당 주의 월요일을 보낸다
     * @param staffId
     *
     * @return roomId와 해당 주차로 필터된 내역을 조회
     *
     */

    // 강사 주간 예약 목록 조회
    @GetMapping("/weekly")
    public List<WeeklyReservationDTO> getWeeklyReservations(
            @RequestParam Long roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate mondayDate,
            @AuthenticationPrincipal(expression = "staffId") Long staffId // 필요 시 활용
    ) {
        return reservationService.getWeeklyReservations(roomId, mondayDate);
    }

    /**
     * [레슨방의 예약을 취소하는 API]
     * 조건: 관리자 계정일 경우에는 모든 예약 삭제 가능 / 강사 계정일시 본인의 예약만 삭제
     *
     */

    // 강사 예약 취소
    @DeleteMapping("/{reservationId}")
    public ResponseEntity<?> cancelReservation(@PathVariable Long reservationId,
                                               @AuthenticationPrincipal CustomUserDetails userDetails) {
        try {
            reservationService.cancelReservation(reservationId, userDetails);
            return ResponseEntity.ok().build();
        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("권한이 없습니다.");
        } catch (EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("예약이 존재하지 않습니다.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("예약 취소 중 오류 발생");
        }
    }

    /**
     * [게스트로 로그인시 레슨방의 예약 현황을 조회할 수 있음]
     * 조회만 가능 / 예약 불가
     * @return TodayReservationDTO
     */

    //당일예약 뷰
    @GetMapping("/today")
    public ResponseEntity<List<TodayReservationDTO>> getTodayReservations() {
        List<TodayReservationDTO> reservations = reservationService.getTodayReservations();
        return ResponseEntity.ok(reservations);
    }

    /**
     * [현장에서 당일 예약을 할 수 있다]
     * 조건: staffId 85L 또는 운영자만 예약 가능
     * 설명: 현장에서 수강생들이 빈 레슨방을 예약할 수 있다
     *
     * @param req TodayReservationRequestDTO{roomId, guestName, startTime, reservedDate}
     * @param userDetails
     * @return 200 ok
     */

    //당일예약
    @PostMapping("/reserve-today")
    public ResponseEntity<?> reserveForGuest(@RequestBody TodayReservationRequestDTO req,
                                            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        // 로그인하지 않았을 경우
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        StaffRoleEnum role = userDetails.getStaffRoleEnum();
        boolean hasReservationPrivilege =
                role == StaffRoleEnum.HEADOFFICE || role == StaffRoleEnum.MANAGER || userDetails.getStaffId().equals(85L);


        // staffId가 85가 아닌 경우 삭제 불가
        if (!hasReservationPrivilege) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("예약이 권한이 없습니다.");
        }

        reservationService.reserveToday(req);
        return ResponseEntity.ok().build();
    }

    /**
     * [당일 예약을 삭제하는 API]
     *
     * 조건: staffId 85 이거나 운영자 아이디로 로그인 했을시에 삭제 가능
     * @param reservationId
     * @param userDetails 로그인 검증
     * @return 200 Ok
     */

    // 당일예약 삭제
    @DeleteMapping("/{reservationId}/guest")
    public ResponseEntity<?> deleteGuestReservation(@PathVariable Long reservationId,
                                                    @AuthenticationPrincipal CustomUserDetails userDetails) {
        // 로그인하지 않았을 경우
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        StaffRoleEnum role = userDetails.getStaffRoleEnum();
        boolean hasReservationPrivilege =
                role == StaffRoleEnum.HEADOFFICE || role == StaffRoleEnum.MANAGER || userDetails.getStaffId().equals(85L);


        // staffId가 85가 아닌 경우 삭제 불가
        if (!hasReservationPrivilege) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("예약이 권한이 없습니다.");
        }

        // 예약 삭제 수행
        reservationService.deleteGuestReservation(reservationId);
        return ResponseEntity.ok().build();
    }


}