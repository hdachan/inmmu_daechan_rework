package inmuu.membermanagement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * [일반 레슨실 예약 주간 설정]
 *
 * 예약 가능한 주간(startDate~endDate)을 정의하는 테이블
 * 매주 토요일 밤 21:00에 자동 생성됨 (예약 주간 리셋 스케쥴러)
 * 예약은 openedAt 이후에만 가능
 * 일반 레슨실과 합주실의 예약 시간 오픈시간을 조절하기 위함
 *
 */
@Entity
@Table(name = "reservation_week_setting")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class ReservationWeekSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate startDate;  // 다음주 월요일

    @Column(nullable = false)
    private LocalDate endDate;    // 다음주 토요일

    @Column(nullable = false)
    private LocalDateTime openedAt;  // 예약 오픈 시간 (토요일 22시)

}


