package inmuu.membermanagement.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UserProfileDTO {

    private String username;
    private Long staffId;
    private Long branchId;
    private String role;
}
