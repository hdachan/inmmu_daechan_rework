package inmuu.membermanagement.entity;

import inmuu.membermanagement.enums.ClassStatusEnum;
import inmuu.membermanagement.enums.ClassDurationEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Where;

import java.time.LocalDate;
import java.time.LocalDateTime;

@BatchSize(size = 10)
@Entity
@Table(name = "class_entity", indexes = {
        @Index(name = "idx_class_branch_user", columnList = "branch_id, user_id"),
        @Index(name = "idx_class_dates", columnList = "start_at, drop_at")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
@Where(clause = "deleted_at IS NULL")
public class ClassEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long classId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id", nullable = false)
    private Staff staff;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @CreationTimestamp
    @Column(nullable = false)
    private LocalDate startAt;

    @Column
    private LocalDate dropAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClassStatusEnum classStatus;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClassDurationEnum classDuration;

    @Column(columnDefinition = "TEXT")
    private String classMemo;

    @Column
    private LocalDateTime deletedAt;

    public void restoreBasedOnBalance(int balance) {
        this.classStatus = (balance >= 2) ? ClassStatusEnum.PAID : ClassStatusEnum.NEED_PAY;
        this.dropAt = null;
    }

    public void markAsDropped(ClassStatusEnum status) {
        if (status != ClassStatusEnum.HOLDING && status != ClassStatusEnum.DROP) {
            throw new IllegalArgumentException("❌ 유효하지 않은 상태입니다.");
        }
        this.classStatus = status;
        this.dropAt = LocalDate.now();
    }

    public void markAsReassignment(ClassStatusEnum status) {
        if (status != ClassStatusEnum.REASSIGNMENT) {
            throw new IllegalArgumentException("❌ 유효하지 않은 상태입니다.");
        }
        this.classStatus = status;
        this.dropAt = null;
    }

    // 메모 수정
    public void updateMemo(String memo) {
            this.classMemo = memo.trim();
    }

    public void updateCourse(Course course){
        if(course != null){
            this.course = course;
        }
    }

    public void updateStatusBasedOnBalance(int balance) {

        if (this.classStatus == ClassStatusEnum.REASSIGNMENT) {
            return; // 상태 유지
        }

        this.classStatus = (balance <= 1) ? ClassStatusEnum.NEED_PAY : ClassStatusEnum.PAID;
    }

    public void updateClassDuration(ClassDurationEnum classDuration) {
        if (classDuration != null ) {
            this.classDuration = classDuration;
        }
    }

    // 명시적 메서드 추가
    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }
}
