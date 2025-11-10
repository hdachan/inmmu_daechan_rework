package inmuu.membermanagement.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Component
public class CustomLoginFailureHandler implements AuthenticationFailureHandler {

    private static final Logger logger = LoggerFactory.getLogger(CustomLoginFailureHandler.class);

    @Override
    public void onAuthenticationFailure(HttpServletRequest request, HttpServletResponse response, AuthenticationException exception) throws IOException, ServletException {

        logger.warn("로그인 실패: " + exception.getClass().getSimpleName() + " - " + exception.getMessage(), exception);

        //실패 원인별로 다른 메시지 설정

        String errorMessage;

        if (exception instanceof BadCredentialsException) {
            errorMessage = "아이디 또는 비밀번호가 잘못되었습니다.";
        }else if (exception instanceof UsernameNotFoundException) {
            errorMessage = "계정이 비활성화되었습니다.";
        }else if (exception instanceof LockedException) {
            errorMessage = "계정이 잠겼습니다.";
        }else{
            errorMessage = "로그인에 실패했습니다.";
        }

        //로그인 페이지로 리다렉트 하면서 에러메시지 전달

        logger.info("!!!!!!!!!!!!!!!!!!!!!!로그인 실패!!!!!!!!!!!!!!!!!!!!!!!!!!!!1" + errorMessage);

        response.sendRedirect("/login?error=" + URLEncoder.encode(errorMessage, StandardCharsets.UTF_8));

    }

}
