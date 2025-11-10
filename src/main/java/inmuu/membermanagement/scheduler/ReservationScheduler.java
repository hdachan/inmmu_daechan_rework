package inmuu.membermanagement.scheduler;

import inmuu.membermanagement.service.ReservationWeekService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReservationScheduler {

    private final ReservationWeekService reservationWeekService;

    // 매주 토요일 밤 9시
    //@Scheduled(initialDelay = 10 * 1000, fixedDelay = Long.MAX_VALUE)
     @Scheduled(cron = "0 0 21 * * SAT", zone = "Asia/Seoul")
    public void scheduleNextWeekSetting() {
        log.info("📆 다음 주 예약 가능 주간 자동 셋팅 실행");
        reservationWeekService.setupNextWeekReservations();
    }
}
