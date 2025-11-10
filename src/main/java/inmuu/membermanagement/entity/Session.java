package inmuu.membermanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;

/**
 * [수강권의 횟수를 관리/조회하는 테이블]
 *
 * 수강생(ClassEntity)이 결제한 수강권의 남은 횟수(balance)를 관리하는 테이블
 *
 * 연관
 * - ClassEntity: 수강생의 수업과 연결
 * - ClassHistory: 출석 처리 시 balance 감소
 * - PayHistory: 결제 시 balance 증가
 *
 * 비즈니스 규칙:
 * - 출석 시 balance 감소(decreaseBalance)
 * - 출석 취소 시 balance 증가 (increaseBalance)
 * - balance가 -10 이하로 떨어지는 경우 예외 발생 -> 무제한 수강을 방지
 *
 * 주의사항:
 * - 출석 처리 시 무단 차감 방지를 위한 최소 잔여 제한(-10)
 *
 */
@Entity
@Table(name = "class_session")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@Where(clause = "deleted_at IS NULL")
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long sessionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private ClassEntity classEntity;

    @Column(nullable = false)
    private int balance;

    @Column
    private LocalDateTime deletedAt;

    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    //수강권 감소 메서드
    public void decreaseBalance(int count){
        if(balance -count < -10){
            throw new IllegalArgumentException("수강권을 충전해 주세요. 잔여 회차가 -10 이하가 될 수 없습니다");
        }
        this.balance -=count;
    }

    //수강권 증가 메서드
    public void increaseBalance(int count){
        this.balance +=count;
    }
}
