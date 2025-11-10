package inmuu.membermanagement.entity;

import jakarta.persistence.Entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * [BANDROOM 전용 예약 주간 설정 엔티티]
 *
 * - 매주 토요일 21:00에 자동 생성됨 (스케줄러)
 * - 예약 가능 기간은 차주 월요일(startDate) ~ 다다음 주 토요일(endDate)
 *
 * 합주실(BANDROOM1, BANDROOM2)의 예약 기간 설정을 위한 테이블
 *
 */
@Entity
@Table(name = "bandroom_reservation_week_setting")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class BandroomReservationWeekSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate startDate; // 이번 주 월요일 (예약 가능 시작)

    @Column(nullable = false)
    private LocalDate endDate; // 다다음주 토요일

    @Column(nullable = false)
    private LocalDateTime openedAt; // 예약 오픈 시간 (월요일 13:00)

}
