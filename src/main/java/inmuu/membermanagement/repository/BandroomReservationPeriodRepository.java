package inmuu.membermanagement.repository;

import inmuu.membermanagement.entity.BandroomReservationWeekSetting;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BandroomReservationPeriodRepository extends JpaRepository<BandroomReservationWeekSetting, Long> {

    Optional<BandroomReservationWeekSetting> findTopByOrderByStartDateDesc();
}
