package inmuu.membermanagement.enums;

/**
 * [강사의 은행 정보를 나타내는 ENUM]
 * - Staff ENTITY 에서 사용됨
 */
public enum BankNameEnum {

    KB("국민은행"),
    SHINHAN("신한은행"),
    WOORI("우리은행"),
    HANA("하나은행"),
    IBK("기업은행"),
    NH("농협은행"),
    KAKAO("카카오뱅크"),
    POST("우체국"),
    TOSS("토스뱅크");

    private final String koreanName;

    BankNameEnum(String koreanName) {
        this.koreanName = koreanName;
    }

    public String getKoreanName() {
        return koreanName;
    }
}
