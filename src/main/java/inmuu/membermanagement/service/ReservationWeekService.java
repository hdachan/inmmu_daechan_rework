package inmuu.membermanagement.service;

import inmuu.membermanagement.entity.ReservationWeekSetting;
import inmuu.membermanagement.repository.ReservationWeekSettingRepository;
import inmuu.membermanagement.repository.RoomReservationRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class ReservationWeekService {

    private final ReservationWeekSettingRepository reservationWeekSettingRepository;

    @Transactional
    public void setupNextWeekReservations() {

        LocalDate today = LocalDate.now();
        DayOfWeek day = today.getDayOfWeek();

//        //토요일이 아닐 경우 바로 종료
//        if (day != DayOfWeek.SATURDAY) return;

        // 다음주 월요일~토요일 날짜 계산
        LocalDate nextMonday = today.plusDays(2);
        LocalDate nextSaturday = nextMonday.plusDays(5);

        //기존 예약 초기화
        //roomReservationRepository.clearFutureReservationsFrom(nextMonday);

        //roomReservationRepository.clearAllReservations();

        //새주차 예약 정보 저장
        reservationWeekSettingRepository.save(
                ReservationWeekSetting.builder()
                        .startDate(nextMonday)
                        .endDate(nextSaturday)
                        .openedAt(LocalDateTime.of(today, LocalTime.of(21, 55)))
                        .build()
        );
    }
}
