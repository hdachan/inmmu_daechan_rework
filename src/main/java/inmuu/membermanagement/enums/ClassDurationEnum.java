package inmuu.membermanagement.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * [클래스의 시수 유형을 나타내는 ENUM]
 * ClassEntity
 */
@Getter
@AllArgsConstructor
public enum ClassDurationEnum {

    THIRTY_MIN("30분"), //10,000원
    ONE_HOUR("1시간"), // 17,000원
    RECORDING("레코딩"), // 1시간  + 2000원
    UNI("입시"), // 35000원
    THEORY("이론"), // 25000원
    ONEDAY("원데이"); // 17,000원

    private final String description;
}
