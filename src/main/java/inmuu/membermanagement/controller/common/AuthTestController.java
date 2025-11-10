package inmuu.membermanagement.controller.common;

import inmuu.membermanagement.service.CustomUserDetails;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthTestController {

    @GetMapping("/api/test/me")
    public CustomUserInfoResponse getCurrentUser(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) {
            // 미인증 시 응답
            return new CustomUserInfoResponse(false, null, null, null, null, null);
        }
        // 인증된 사용자 정보 반환
        return new CustomUserInfoResponse(
                true,
                userDetails.getUsername(),
                userDetails.getStaffId(),
                userDetails.getBranchId(),
                userDetails.getAuthorities().toString(),
                userDetails.getPassword() // 실제 운영에선 password는 노출X!
        );
    }

    // DTO: 응답용 (원하는 필드만 추가/제거하세요)
    public static class CustomUserInfoResponse {
        public boolean authenticated;
        public String username;
        public Long staffId;
        public Long branchId;
        public String authorities;
        public String password; // 테스트용, 실제 서비스에서는 절대 반환 금지

        public CustomUserInfoResponse(boolean authenticated, String username, Long staffId, Long branchId, String authorities, String password) {
            this.authenticated = authenticated;
            this.username = username;
            this.staffId = staffId;
            this.branchId = branchId;
            this.authorities = authorities;
            this.password = password;
        }
    }
}
