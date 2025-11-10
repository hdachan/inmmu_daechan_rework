package inmuu.membermanagement.enums;

import lombok.Getter;

/**
 *  [ Staff의 ROLE을 나타내는 ENUM ]
 *  Staff
 *
 */
@Getter
public enum StaffRoleEnum {

    HEADOFFICE("본사팀"),
    MANAGER("운영자"),
    INSTRUCTOR("강사"),
    RESERVATION("예약"),
    GUEST("게스트");

    private final String displayName;

    StaffRoleEnum(String displayName){
        this.displayName = displayName;
    }

}
