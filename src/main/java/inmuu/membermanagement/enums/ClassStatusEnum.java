package inmuu.membermanagement.enums;

/**
 * [Session.balance에 따른 수강생에 현재 상태를 나타내는 ENUM]
 * -ClassEntity
 */
public enum ClassStatusEnum {

    PAID("결제"), // 정상 수강상태
    HOLDING("홀딩"), // 수강 일시정지상태
    DROP("종료"), // 수강 중지상태
    RETURN("복귀"), // 수강상태로 다시 돌아옴
    NEED_PAY("재결제"), // 수강권 부족 상태
    REASSIGNMENT("재배정");  // 재배정중인 상태

    private final String displayName;

    private ClassStatusEnum(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}