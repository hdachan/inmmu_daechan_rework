package inmuu.membermanagement.entity;

import inmuu.membermanagement.enums.AttendanceStatusEnum;
import inmuu.membermanagement.enums.ClassDurationEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Where;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * [수강 이력 엔티티]
 *
 * - 수강생 1인(CalssEntity)의 1회 출석 기록을 저장
 *
 * 연관관계
 * - ClassEntity: 수강생 수업 정보 (누가 수업을 듣는지)
 * - Session: 수강권 정보 (차감 대상 세션)
 *
 * 회차정보
 * - round: "3-1" 형식 문자열 (3회차 수업의 1번째 시간)
 * - roundFirst, roundSecond: 숫자 컬럼으로 각각 분리 저장
 *
 * 인덱스 최적화
 * - class_id, session_id, attendedAt에 인덱스 적용
 *
 * 출석 취소는 가장 최근 회차만 가능
 *
 */
@Entity
@Table(name = "class_history", indexes = {
        @Index(name="idx_class_history_class_id", columnList = "class_id"),
        @Index(name="idx_class_history_session_id", columnList = "session_id"),
        @Index(name = "idx_class_history_attendedAt", columnList = "attendedAt")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@Where(clause = "deleted_at IS NULL")
public class ClassHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    // 출석 주인: 어떤 수업에 대한 출석인지
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="class_id", nullable = false)
    private ClassEntity classEntity;

    // 어떤 수강권을 차감했는지
    @ManyToOne
    @JoinColumn(name = "session_id", nullable = false)
    private Session session;

    // 출석 상태 (ATTENDANCE / CANCEL)
    @Enumerated(EnumType.STRING)
    @Column
    private AttendanceStatusEnum attendanceStatus;

    // 출석한 날짜 (ex. 2025-07-17)
    @Column(nullable = false, updatable = false)
    private LocalDate attendedAt;

    // '3-4' 형식의 회차 문자열
    @Column(nullable = false)
    private String round;

    // 앞자리 숫자: 몇 번째 수업인가 (예: 3)
    @Column(nullable = false)
    private int roundFirst;  // '3-4'에서 앞자리 숫자 (3)

    // 뒷자리 숫자: 해당 수업 내 몇 번째 시간인가 (예: 4)
    @Column(nullable = false)
    private int roundSecond; // '3-4'에서 뒷자리 숫자 (4)

    // 소프트 삭제 시간 (null이면 살아있는 출석)
    @Column
    private LocalDateTime deletedAt;


    // 1) 새로 추가: classDuration 필드
    @Enumerated(EnumType.STRING)
    @Column
    private ClassDurationEnum classDuration;


    public ClassHistory(ClassEntity classEntity, Session session, LocalDate attendedAt, ClassDurationEnum classDuration , AttendanceStatusEnum status, int roundFirst, int roundSecond) {

        this.classEntity = classEntity;
        this.session = session;
        this.attendanceStatus = status;
        this.attendedAt = attendedAt;
        this.classDuration = classDuration;
        this.round = roundFirst +  "-" + roundSecond;

        this.roundFirst = roundFirst;
        this.roundSecond = roundSecond;

    }


    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }



}
