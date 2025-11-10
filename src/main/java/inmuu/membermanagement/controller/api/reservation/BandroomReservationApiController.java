package inmuu.membermanagement.controller.api.reservation;

import inmuu.membermanagement.controller.api.reservation.dto.BandroomDeleteRequestDTO;
import inmuu.membermanagement.controller.api.reservation.dto.BandroomReservationRequestDTO;
import inmuu.membermanagement.controller.api.reservation.dto.WeeklyReservationDTO;
import inmuu.membermanagement.entity.BandroomReservationWeekSetting;
import inmuu.membermanagement.repository.BandroomReservationPeriodRepository;
import inmuu.membermanagement.service.CustomUserDetails;
import inmuu.membermanagement.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

//밴드 합주실 예약 관련 API
@Slf4j
@RestController
@RequestMapping("/api/guest/reservations")
@RequiredArgsConstructor
public class BandroomReservationApiController {

    private final BandroomReservationPeriodRepository bandroomReservationPeriodRepository;
    private final ReservationService reservationService;

    /**
     * 합주실 예약 가능 기간 정보를 조회함
     * 가장 최근의 예약 기간 설정(startDate ~ endDate)과 예약 오픈 시간(openAt)을 응답함
     * 예약 기간 정보가 없을 경우 404 응답을 반환함
     * @return 성공시 startDate(예약 시작일), endDate(예약 종료일) ,openedAt(예약 오픈 시간) 반환
     */

    @GetMapping("/week-setting")
    public ResponseEntity<Map<String, Object>> getReservationWeekPeriod() {

        // 비즈니스 로직 없이 단순 DB 조회
        // 하나의 Repository 메서드만 호출
        // 도메인 간 결합 로직이 없음
        // 트랜잭션 제어가 필요 없음

        //최신 예약 설정 정보 조회
        return bandroomReservationPeriodRepository.findTopByOrderByStartDateDesc()
                .map(setting -> {
                    // 클라이언트에게 응답할 예약 기간 정보 구성
                    Map<String, Object> response = new HashMap<>();
                    response.put("startDate", setting.getStartDate()); // 예약 시작일 (월요일)
                    response.put("endDate", setting.getEndDate());     // 예약 종료일 (토요일)
                    response.put("openedAt", setting.getOpenedAt());   // 예약 오픈 시간
                    return ResponseEntity.ok(response);
                })
                .orElseGet(() -> {
                    //예약 설정 정보가 없을 경우 -> 에러 메시지 구성 및 404 반환
                    Map<String, Object> error = new HashMap<>();
                    error.put("message", "예약 가능 기간이 없습니다.");
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
                });
    }

    /**
     * [합주실의 주간 예약 현황을 조회함]
     *
     * - 요청된 roomID에 대해 가장 최근 설정된 예약 가능 주간을 기준으로
     *   해당 기간의 예약 목록을 반환
     * - 설정된 예약 주간 정보가 없을 경우 IllegalStateException이 발생
     *
     * @param roomId 조회할 합주실 ID
     *               밴드룸은 2개의 roomId만 사용 24->7층 / 25->5층
     * @return 주간 예약 현황 목록 (날짜 및 시간별 예약 정보 포함)

     */

    @GetMapping("/week")
    public List<WeeklyReservationDTO> getGuestWeeklyReservations(@RequestParam Long roomId) {

        // 가장 최근의 예약 가능 주간 설정 정보 조회
        BandroomReservationWeekSetting setting = bandroomReservationPeriodRepository
                .findTopByOrderByStartDateDesc()
                .orElseThrow(() -> new IllegalStateException("예약 가능 기간이 없습니다."));

        return reservationService.getWeeklyReservations(roomId, setting.getStartDate(), setting.getEndDate());

    }

    //예약
    //합주실 예약
    @PostMapping("/reserve-bandRoom")
    public ResponseEntity<?> reserveForGuest(@RequestBody @Valid BandroomReservationRequestDTO req,
                                             BindingResult bindingResult,
                                             @AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }

        reservationService.reserveWithPassword(req);
        return ResponseEntity.ok().build();
    }

    /**
     * [합주실의 예약을 삭제하는 API 컨트롤러]
     *
     * 조건 - ROLE_GUEST는 dto.password와 reservation.password가 일치할때 삭제 가능 / 운영자(ROLE_HEADOFFICE, ROLE_MANAGER)는 비밀번호 없이 삭제 가능
     * 예외 - 비밀번호 불일치 시 400 BadRequest 반환
     * 설명 - 일반 사용자는 비밀번호가 일치해야 삭제 가능하며, 운영자는 모든 예약을 비밀번호 없이 삭제할 수 있음
     * @param dto reservationId, password
     * @param userDetails 현재 로그인한 사용자 정보(권한 판별용)
     * @return 삭제 성공 또는 실패 응답 메세지

     */

    @PostMapping("/delete")
    public ResponseEntity<?> deleteGuestReservation(
            @RequestBody BandroomDeleteRequestDTO dto,
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {

        //관리자는 모든 예약 삭제 가능
        boolean isManager = userDetails != null &&
                (userDetails.isHeadoffice() || userDetails.isBranchManager());

        // deleted가 true 이면  deleteIfAuthorizedOrPasswordMatches 코드 실행
        boolean deleted = reservationService.deleteIfAuthorizedOrPasswordMatches(
                dto.getReservationId(),
                dto.getPassword(),
                isManager
        );

        if (!deleted) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "비밀번호가 일치하지 않습니다."));
        }

        return ResponseEntity.ok(Map.of("message", "예약이 삭제되었습니다."));
    }
}
