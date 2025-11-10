package inmuu.membermanagement.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.RememberMeServices;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Collection;

@Component
public class CustomLoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Lazy
    @Autowired
    private final RememberMeServices rememberMeServices;

    public CustomLoginSuccessHandler(@Lazy RememberMeServices rememberMeServices){
        this.rememberMeServices = rememberMeServices;
    }


    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException, ServletException {

        // ✅ RememberMe 쿠키 생성 수동 호출
        //rememberMeServices.loginSuccess(request, response, authentication);

        String targetUrl = determineTargetUrl(authentication);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }


    //ROLE에 따라 리다이렉트할 URL을 설정
    private String determineTargetUrl(Authentication authentication) {
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();

        //운영자 로그인
        if(authorities.stream().anyMatch(auth -> auth.getAuthority().equals("ROLE_MANAGER")
                || auth.getAuthority().equals("ROLE_HEADOFFICE"))) {
            return "/manager/users/userList";
        }else if(authorities.stream().anyMatch(auth -> auth.getAuthority().equals("ROLE_INSTRUCTOR"))){ // 강사로그인

            return "/instructor/userAttendList";
        }
        else{
            return "/reservation/todayReservationView";
        }
    }

}
