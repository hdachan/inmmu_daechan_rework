package inmuu.membermanagement.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "instructor_monthly_report", indexes = {
        @Index(name = "idx_report_year_month_branch", columnList = "reportYear, reportMonth, branchId"),
        @Index(name = "idx_staff_id", columnList = "staffId")
})
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class InstructorMonthlyReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ✅ 기본 식별 필드
    @Column(nullable = false)
    private Long staffId;

    @Column(nullable = false)
    private Long branchId;

    @Column(nullable = false)
    private String staffName;

    @Column(nullable = false)
    private String loginId;

    // 리포트 시점 정보
    @Column(nullable = false)
    private Integer reportYear;

    @Column(nullable = false)
    private Integer reportMonth;

    @Column
    private LocalDate reportDate; // 말일 기준

    // 통계 항목
    private Long needPayOrPaidCount;
    private Long dropCount;
    private Long holdingCount;

    private Long oneHourCount;
    private Long thirtyMinCount;
    private Long recording;
    private Long uni;
    private Long theory;

    @Column(name = "oneday")
    private Long oneDay;

    private Long regTrialLessonCount;
    private Long notRegTrialLessonCount;

    private Long incentive1;
    private Long incentive2;
    private Long incentive3;
    private Long incentive4;

    @Column(
            name = "extra_pay",
            nullable = false,
            columnDefinition = "INT NOT NULL DEFAULT 0"
    )
    private int extraPay = 0;

    @Column(name = "base_rate")
    private Integer baseRate;

}
