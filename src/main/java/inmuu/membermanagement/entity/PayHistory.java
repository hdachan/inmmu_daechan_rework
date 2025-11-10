package inmuu.membermanagement.entity;

import inmuu.membermanagement.enums.PayMethodNameEnum;
import inmuu.membermanagement.enums.PayRefundDetailEnum;
import inmuu.membermanagement.enums.PayStatusNameEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 *  [결제 히스토리 이력 테이블]
 *  수강권(Session) 결제 또는 환불 발생 시 기록되는 일겨 테이블
 *  하나의 ClassEntity(수강생 수업)에 연결된 결제 내역 기록
 *
 *  연관관계
 *  - 결제시에 Session.balance 추가 / 환불시 Session.balance 차감
 *  - ClassEntity: 어떤 수강생 ㅜㅅ업에 대한 결제인지 명시
 *
 */
@Entity
@Table(name = "pay_history", indexes = {
        @Index(name="idx_pay_date", columnList = "pay_date")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)  // ✅ JPA 기본 생성자 보호
@AllArgsConstructor
@Builder
public class PayHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long payHistoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="session_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Session session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private ClassEntity classEntity;

    @Column(nullable = false)
    private int count;

    @Column(nullable = false)
    private LocalDate payDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PayStatusNameEnum payStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PayMethodNameEnum payMethod;

    @Enumerated(EnumType.STRING)
    @Column
    private PayRefundDetailEnum payRefundDetail;

    // ✅ 정적 팩토리 메서드 적용 (객체 생성을 더 명확하게)
    public static PayHistory createPayHistory(Session session, ClassEntity classEntity, int sessionCount, LocalDate purchaseDate, PayStatusNameEnum payStatus,
                                                 PayMethodNameEnum payMethod, PayRefundDetailEnum payRefund) {
        return new PayHistory(
                null,
                session,
                classEntity,
                sessionCount,  // ✅ 환불은 음수 값으로 저장
                purchaseDate,
                payStatus,
                payMethod,
                payRefund
        );
    }
}
