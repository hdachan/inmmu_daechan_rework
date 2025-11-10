package inmuu.membermanagement.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Slf4j
@ControllerAdvice(basePackages = "inmuu.membermanagement.controller.web")
public class GlobalExceptionHandler {

    // ✅ 403 권한 오류 처리 (접근 거부)
    @ResponseStatus(HttpStatus.FORBIDDEN) // HTTP 상태 코드 403 반환
    @ExceptionHandler(AccessDeniedException.class) // 🔥 올바른 예외 클래스로 수정
    public String handleAccessDeniedException(AccessDeniedException ex, Model model) {
        log.warn("403 Forbidden 오류 발생: {}", ex.getMessage());
        model.addAttribute("errorMessage", "접근 권한이 없습니다.");
        return "error/403"; // ✅ 403 페이지로 이동
    }

    // ✅ 401 인증 실패 처리 (로그인 실패, 인증 문제)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(BadCredentialsException.class) // 🔥 로그인 실패에 맞는 예외 클래스로 변경
    public String handleAuthException(BadCredentialsException ex, Model model) {
        log.warn("401 Unauthorized 오류 발생: {}", ex.getMessage());
        model.addAttribute("errorMessage", "아이디 또는 비밀번호가 잘못되었습니다.");
        return "error/401"; // ✅ 로그인 실패 페이지
    }

    // ✅ 500 서버 내부 오류 처리
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class) // 🔥 `Exception.class` 핸들러는 하나만 존재하도록 수정
    public String handleGeneralException(Exception ex, Model model) {
        log.error("서버 내부 오류 발생: {}", ex.getMessage());
        model.addAttribute("errorMessage", "서버 내부 오류가 발생했습니다.");
        return "error/500"; // ✅ 500 에러 페이지로 이동
    }

    @ExceptionHandler(InvalidSessionPurchaseException.class)
    public String handleInvalidSessionPurchase(InvalidSessionPurchaseException ex,
                                               RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/manager/classes/classManageList"; // 다시 수강권 등록 페이지로 리디렉션
    }

}

