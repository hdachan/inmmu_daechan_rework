package inmuu.membermanagement.controller.common;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;


@Controller
public class LoginController {


    @GetMapping("/")
    public String rootRedirect(Authentication authentication) {

        if (authentication != null && authentication.isAuthenticated()) {
            // 이미 로그인 되어있는 경우 권한별 리다이렉트
            if (hasRole(authentication, "ROLE_HEADOFFICE") || hasRole(authentication, "ROLE_MANAGER")) {
                return "redirect:/manager/users/userList";
            } else if(hasRole(authentication, "ROLE_RESERVATION")){
                return "redirect:/reservation/todayReservationView";
            } else if(hasRole(authentication, "ROLE_INSTRUCTOR")){
                return "redirect:/instructor/userAttendList";
            }

        }
        // 로그인되지 않은 경우 로그인 페이지 표시
        return "pages/login"; // ← 로그인 템플릿 경로
    }

    @GetMapping("/login")
    public String loginRedirect(Authentication authentication) {

        if (authentication != null && authentication.isAuthenticated()) {
            // 이미 로그인 되어있는 경우 권한별 리다이렉트
            if (hasRole(authentication, "ROLE_HEADOFFICE") || hasRole(authentication, "ROLE_MANAGER")) {
                return "redirect:/manager/users/userList";
            } else if(hasRole(authentication, "ROLE_RESERVATION")){
                return "redirect:/reservation/todayReservationView";
            } else if(hasRole(authentication, "ROLE_INSTRUCTOR")){
                return "redirect:/instructor/userAttendList";
            }
        }
        // 로그인되지 않은 경우 로그인 페이지 표시
        return "pages/login"; // ← 로그인 템플릿 경로
    }

    private boolean hasRole(Authentication auth, String role) {
        return auth.getAuthorities().stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals(role));
    }
    

}
