package inmuu.membermanagement.entity;

import inmuu.membermanagement.enums.RegStatusEnum;
import inmuu.membermanagement.enums.UserReferEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Where;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**

 [회원 정보 엔티티 - User]

 인생뮤직 회원(수강생) 정보를 관리하는 핵심 테이블
 하나의 User는 하나의 지점(Branch)에 소속되며, 수강 내역은 ClassEntity를 통해 연결됨

 주요 역할:
 회원 등록 상태 관리 (regStatus: REG, NOT_REG, REG_LATER, DEACTIVATED)
 휴대폰 번호 중복 체크는 phoneForUnique(가상 컬럼)로 관리
 Soft Delete 방식 운영 (deleted_at 기반 @Where 필터링)

 체험레슨 관련 필드:
 trialStaff: 체험 수업 담당 강사
 trialCourse: 체험 수업 과목
 trialMemo: 유입 경로나 상담 내용 기록

 인덱스 구성:
 phone, username, join_at, branch_id 등 검색 최적화용 인덱스 포함

 기타 관리 항목:
 aligo: 알리고 문자 수신 동의 여부
 isTexted: 문자 발송 여부 확인 플래그

 실무 주의:

 수정 시 trimFields()로 공백 자동 제거
 삭제 시 @Where와 deletedAt으로 실제 SELECT에서 제외됨
 */


@Entity
@Where(clause = "deleted_at IS NULL")
@Table(name="users", indexes = {
        @Index(name = "idx_username", columnList = "username"),
        @Index(name = "idx_phone", columnList = "phone", unique = true),
        @Index(name = "idx_join_at", columnList = "join_at"),
        @Index(name = "idx_branch_id", columnList = "branch_id")
})

@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "branch_id", nullable = false)
    private Branch branch;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RegStatusEnum regStatus = RegStatusEnum.REG;

    @Column(nullable = false, length = 100)
    private String username;

    @Column(nullable = false)
    private LocalDate birth;

    @Column(nullable = false, length = 20)
    private String phone;

    @Column(name = "phone_for_unique",
            insertable = false,
            updatable = false,
            columnDefinition = "VARCHAR(20) GENERATED ALWAYS AS (IF(deleted_at IS NULL, phone, NULL)) STORED")
    private String phoneForUnique;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserReferEnum userRefer;

    @Column(length = 50)
    private String userReferDetail;

    @Column(length = 20)
    private String secondPhone;

    @Column(nullable = false, length = 100)
    private String location;

    @Column(nullable = false, length = 100)
    private String locationDetail;

    @Column(nullable = false)
    private LocalDate joinAt;

    @Column(nullable = false)
    private boolean aligo = false;

    @Column(nullable = false)
    private boolean isTexted = false;

    //여러명의 User가 하나의 Staff 참조
    //@JoinColumn(name = "trial_staff_id")
    //현재 엔티티가 외래 키 컬럼의 이름을 trial_staff_id로 지정하도록 설정
    //즉 User 테이블이 Staff 엔티티의 id를 참조하는 외래키 (trial_staff_id칼럼) 을 가짐
    //foreignKey = @ForeignKey(name = "fk_user_trial_staff") 외래키의 제약 조건 이름을 직접 지정하여 가독성을 높이고 유지보수를 쉽게 하기 위함
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trial_staff_id", foreignKey = @ForeignKey(name = "fk_user_trial_staff"))
    private Staff trialStaff;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trial_course_id", foreignKey = @ForeignKey(name = "fk_user_trial_course"))
    private Course trialCourse;

    @Column(columnDefinition = "TEXT")
    private String trialMemo;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // 📌 INSERT 또는 UPDATE 전에 자동 실행
    @PrePersist
    @PreUpdate
    private void trimFields() {
        if (location != null) location = location.trim();
        if (locationDetail != null) locationDetail = locationDetail.trim();
    }

    public void markAsRegistered() {
        if (this.regStatus != RegStatusEnum.REG) {
            this.regStatus = RegStatusEnum.REG;
        }
    }

    public void markAsNotRegistered() {
        if (this.regStatus == RegStatusEnum.REG) {
            this.regStatus = RegStatusEnum.NOT_REG;
        }
    }

    public void markAsNotRegisteredLater() {
        if (this.regStatus != RegStatusEnum.REG) {

            this.regStatus = RegStatusEnum.REG_LATER;

        }
    }


    //알리고 체크
    public void markAligo (boolean aligo){
        this.aligo = aligo;
    }

    //문자 체크
    public void markTexted (boolean texted){
        this.isTexted = texted;
    }

    //유저 수정
    public void updateUsername(String username){
        if(username != null) this.username = username.trim();
    }


    public void updateContact(String phone, String secondPhone){
        if(phone != null) this.phone = phone;
        if(secondPhone != null) this.secondPhone = secondPhone;
    }

    public void assignTrialStaff(Staff staff){
        if(staff != null) this.trialStaff = staff;
    }

    public void updateTrialMemo (String memo){
        this.trialMemo = (memo != null && !memo.trim().isEmpty()) ? memo.trim() : null;
        //trim 앞뒤 공백 제거
        // 공백만 있다면 null로 치환
    }

    public void updateJoinAt (LocalDate trialDate){
        this.joinAt = trialDate;
    }

    public void updateUserInfo(String username,String phone, String secondPhone, Staff trialStaff, String trialMemo, LocalDate trialAt){
        updateUsername(username);
        updateContact(phone, secondPhone);
        assignTrialStaff(trialStaff);
        updateTrialMemo(trialMemo);
        updateJoinAt(trialAt);
    }

    public void softDelete() {
        this.deletedAt = LocalDateTime.now();
    }


}

