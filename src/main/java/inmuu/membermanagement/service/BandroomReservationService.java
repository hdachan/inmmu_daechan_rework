package inmuu.membermanagement.service;


import inmuu.membermanagement.entity.BandroomReservationWeekSetting;
import inmuu.membermanagement.repository.BandroomReservationPeriodRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BandroomReservationService {

    private final BandroomReservationPeriodRepository bandroomReservationPeriodRepository;

    //이번주 월요일부터 2주 후 토요일까지 예약 가능한 기간을 저장, 현재 시간을 예약 오픈 시간 openedAt으로 설정
    @Transactional
    public void setupTwoWeekReservationPeriod() {

        LocalDate today = LocalDate.now(); // 현재 날짜를 가져옴
        LocalDate monday = today.minusDays(today.getDayOfWeek().getValue() - 1); // 이번주 월요일을 구함
        LocalDate aWeekLaterSaturday = monday.plusWeeks(1).with(DayOfWeek.SATURDAY); //월요일을 기준으로 2주후의 토요일을 계산

        bandroomReservationPeriodRepository.save(
                BandroomReservationWeekSetting.builder()
                        .startDate(monday)
                        .endDate(aWeekLaterSaturday)
                        .openedAt(LocalDateTime.now()) // or LocalDateTime.of(today, LocalTime.of(13, 0))
                        .build()
        );
    }
}
