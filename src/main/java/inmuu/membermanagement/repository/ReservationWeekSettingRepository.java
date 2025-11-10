package inmuu.membermanagement.repository;

import inmuu.membermanagement.entity.ReservationWeekSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface ReservationWeekSettingRepository extends JpaRepository<ReservationWeekSetting, Long> {

    // 가장 최근 셋팅된 주간 정보 조회
    Optional<ReservationWeekSetting> findTopByOrderByStartDateDesc();


}
