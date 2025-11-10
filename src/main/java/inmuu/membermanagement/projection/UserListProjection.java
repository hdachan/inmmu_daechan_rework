package inmuu.membermanagement.projection;

import inmuu.membermanagement.enums.RegStatusEnum;
import inmuu.membermanagement.enums.UserReferEnum;

import java.time.LocalDate;

public interface UserListProjection {

    Long getUserId();
    String getUsername();
    String getPhone();
    String getSecondPhone();
    RegStatusEnum getRegStatus();
    String getTrialCourseName(); // 추가
    String getTrialStaffName();
    LocalDate getJoinAt();
    boolean getAligo();
    boolean getIsTexted();
    UserReferEnum getUserRefer();
    String getUserReferDetail();
    String getTrialMemo();
}
