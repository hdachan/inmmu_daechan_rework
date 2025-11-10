package inmuu.membermanagement.repository;

import inmuu.membermanagement.entity.Room;
import inmuu.membermanagement.entity.RoomReservation;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface RoomReservationRepository extends JpaRepository<RoomReservation, Long> {

    //특정 roomId에 대해 startDate~endDate 사이의 예약 목록을 조회
    List<RoomReservation> findByRoom_RoomIdAndReservedDateBetween(Long roomId, LocalDate startDate, LocalDate endDate);

    // 특정 방의 특정 날짜 목록에 해당하는 예약 전체 조회 (중복 검사용)
    List<RoomReservation> findByRoomAndReservedDateIn(Room room, List<LocalDate> reservedDates);

    @Modifying
    @Transactional
    @Query("DELETE FROM RoomReservation")
    void clearAllReservations();

    @Query("SELECT rr FROM RoomReservation rr " +
            "JOIN FETCH rr.room r " +
            "JOIN FETCH rr.staff s " +
            "WHERE rr.reservedDate = :targetDate")
    List<RoomReservation> findAllByReservedDate(@Param("targetDate") LocalDate targetDate);

    Optional<RoomReservation> findByRoom_RoomIdAndReservedDateAndStartTime(
            Long roomId, LocalDate reservedDate, LocalTime startTime);

    boolean existsByRoomAndReservedDateAndStartTime(Room room, LocalDate reservedDate, LocalTime startTime);


}
