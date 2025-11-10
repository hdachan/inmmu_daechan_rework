package inmuu.membermanagement.scheduler;

import inmuu.membermanagement.service.BandroomReservationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BandroomReservationScheduler {

    private final BandroomReservationService bandroomReservationService;

    // 매주 월요일 오후 1시
    @Scheduled(cron = "0 0 13 * * MON", zone = "Asia/Seoul")
    public void openBandroomReservations() {
        log.info("합주실 예약 기간 자동 오픈 실행");
        bandroomReservationService.setupTwoWeekReservationPeriod();
    }

}
