package inmuu.membermanagement.dto;

import inmuu.membermanagement.enums.StaffRoleEnum;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StaffDTO {
    private Long staffId;
    private String staffName;
    private StaffRoleEnum role; // ✅ 역할 (강사, 운영자 등)

    public StaffDTO(Long staffId, String staffName, StaffRoleEnum role) {
        this.staffId = staffId;
        this.staffName = staffName;
        this.role = role;
    }
}
