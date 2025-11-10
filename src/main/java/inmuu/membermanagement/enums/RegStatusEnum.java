package inmuu.membermanagement.enums;

/**
 * [ 회원의 등록 상태를 나타낸다]
 * - User
 */
public enum RegStatusEnum {
    REG, //등록
    NOT_REG, //미등록
    REG_LATER // 당월등록이 아닌 등록 -> 강사 시수처리를 위한 ENUM
}
