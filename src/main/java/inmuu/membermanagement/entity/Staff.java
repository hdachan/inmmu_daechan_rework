package inmuu.membermanagement.entity;

import inmuu.membermanagement.converter.AccountEncryptConverter;
import inmuu.membermanagement.converter.PhoneEncryptConverter;
import inmuu.membermanagement.enums.BankNameEnum;
import inmuu.membermanagement.enums.StaffRoleEnum;
import inmuu.membermanagement.enums.StaffStatusEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * [직원/강사 계정 엔티티 - Staff]
 *
 * 본사 운영자, 지점 관리자, 강사 등 모든 직원의 공통 정보를 저장하는 테이블
 * 지점(Branch), 담당 과목(Course)과 연결되어 있으며, 로그인 계정 역할도 수행
 * 삭제 시 soft delete 방식 사용 (deletedAt)
 *
 * 보안 요소:
 * - 비밀번호는 해시 값(passwordHash)으로 저장됨
 * - 휴대폰 번호는 AES256 암호화(PhoneEncryptConverter) + SHA256 해시(phoneHash)
 * - 계좌번호도 AES256 암호화(AccountEncryptConverter)
 *
 * 권한 구분:
 * - HEADOFFICE: 본사 운영자 (모든 지점 접근 가능)
 * - BRANCH_MANAGER: 지점 관리자 (본인 지점만 관리)
 * - INSTRUCTOR: 강사 (본인 수업만 조회 가능)
 *
 * 급여 항목:
 * - baseRate: 기본 시급 (기본값: 17,000원)
 * - bankName, accountNumber: 급여 송금을 위한 정보
 *
 * 인덱스 최적화:
 * - loginId, staffName, role+status에 복합 인덱스 적용
 *
 * 관련 기능:
 * - 로그인 인증
 * - 강사 출석/급여 통계
 *
 */

@Entity
@Table(name="staff", indexes = {
        @Index(name = "idx_staff_name", columnList = "staff_name"),
        @Index(name = "idx_login_id", columnList = "login_id", unique = true),
        @Index(name = "idx_staff_role_status", columnList = "role, staff_status")
})
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
//@Where(clause = "deleted_at IS NULL")
public class Staff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long staffId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false, length = 100)
    private String staffName;

    @Column(name="login_id", length=100, unique=true, nullable=false)
    private String loginId;

    @Convert(converter = PhoneEncryptConverter.class)
    @Column(name="phone", length=255, unique=true, nullable=false)
    private String phone;

    @Column(name = "phone_hash",
            length = 64, nullable = true, unique = true)
    private String phoneHash;

    @Column(nullable = false)
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate staffBirth;

    @Column(nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StaffRoleEnum role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StaffStatusEnum staffStatus;

    @CreationTimestamp
    @Column(nullable = false)
    private LocalDate joinAt;

    @Column
    private LocalDateTime deletedAt;

    @Column(name = "base_rate", columnDefinition = "INT DEFAULT 17000")
    private Integer baseRate = 17000;

    @Enumerated(EnumType.STRING)
    @Column(name = "bank_name", length = 50)
    private BankNameEnum bankName;

    @Convert(converter = AccountEncryptConverter.class)
    @Column(name = "account_number", length = 255)
    private String accountNumber;

    public Staff(String staffName, String loginId, LocalDate joinAt, LocalDate staffBirth, Branch branch, Course course) {
        this.staffName = staffName;
        this.loginId = loginId;
        this.staffBirth= staffBirth;
        this.branch = branch;
        this.course = course;
    }

    public Staff(String staffName, String loginId, LocalDate staffBirth, String passwordHash,Branch branch, StaffRoleEnum staffRole,StaffStatusEnum staffStatus, Course course) {
        this.staffName = staffName;
        this.loginId = loginId;
        this.staffBirth = staffBirth;
        this.passwordHash = passwordHash;
        this.branch = branch;
        this.role = staffRole;
        this.staffStatus = staffStatus;
        this.course = course;
    }

    public void PasswordReset(String passwordHash){
        this.passwordHash = passwordHash;
    }

    // 명시적 메서드 추가
    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public void updateBaseRate(int baseRate){
        this.baseRate = baseRate;
    }

    public void updateBankName(BankNameEnum bankName){
        this.bankName = bankName;
    }

    public void updateAccountNumber(String accountNumber){
        this.accountNumber = accountNumber;
    }

}




