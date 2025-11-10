package inmuu.membermanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * [예약 내역을 조회하는 테이블]
 *
 * 운영자: 모든 레슨방/밴드룸의 예약 컨트롤 가능
 *
 * 강사: 레슨방의 예약/삭제 가능
 *
 * 게스트
 * 밴드룸: 비밀번호 일치시 예약 가능
 * 레슨방: 예약내역 조회만 가능
 *
 */
@Entity
@Table(name = "room_reservation",
        uniqueConstraints = {
                @UniqueConstraint(name = "uq_room_time", columnNames = {"room_id", "reserved_date", "start_time"})
        },
        indexes = {
                @Index(name = "idx_room_date_time", columnList = "room_id, reserved_date, start_time")
        }
)
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class RoomReservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reservationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id", nullable = false)
    private Staff staff;

    @Column(length = 50)
    private String guestName;

    @Column(name = "reservation_password", length = 10)
    private String reservationPassword;

    @Column(name = "reserved_date", nullable = false)
    private LocalDate reservedDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

}
