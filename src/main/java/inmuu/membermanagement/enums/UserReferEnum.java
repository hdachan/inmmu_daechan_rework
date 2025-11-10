package inmuu.membermanagement.enums;

import lombok.Getter;

/**
 * [유저의 유입경로를 나타내는 ENUM]
 * - User
 *
 */

@Getter
public enum  UserReferEnum {

    BLOG("블로그"),
    POWER_LINK("파워링크"),
    COMMUNITY("소모임"),
    DANGGEUN("당근마켓"),
    INSTAGRAM("인스타"),
    FACEBOOK("페이스북"),
    FRIEND_RECOMMENDATION("지인소개"),
    OFFLINE_BANNER("오프라인 배너"),
    NAVER_MAP("네이버 지도"),
    RETURNING("복귀"),
    EXISTING("기존"),
    WEBSITE("홈페이지");

    private final String displayName;

    UserReferEnum(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

}
