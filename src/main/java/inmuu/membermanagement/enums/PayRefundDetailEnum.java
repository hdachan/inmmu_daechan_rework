package inmuu.membermanagement.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * [환불 사유에 대한 ENUM]
 * - PayHistory ENUM
 */
@Getter
@AllArgsConstructor
public enum PayRefundDetailEnum {
    PERSONAL_REASON("개인사정"),
    INSTRUCTOR_REASSIGNMENT("강사재배정"),
    DISSATISFACTION("불만족"),
    OTHER("기타");

    private final String description; //타임리프에서 자동으로 참조 가능

}
